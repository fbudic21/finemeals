import axios, { type AxiosRequestConfig } from "axios";
import { store } from "../redux/store";
import { clearAuthState, refreshTokenSuccess } from "../redux/login/loginActions";
import { ApiError } from "../types/apiError";
import type { ErrorDTO } from "../types/dto/error";

const AUTH_PATHS = ['/auth/login', '/auth/register', '/auth/refresh-token', '/auth/reset-password']

export const finemealsApi = axios.create({
    baseURL: import.meta.env.VITE_API_BASE_URL,
    headers: {
        'Content-Type': 'application/json'
    },
});

finemealsApi.interceptors.request.use((config) => {
    const accessToken = store.getState().login.user?.access;
    if (accessToken) {
        config.headers.Authorization = `Bearer ${accessToken}`;
    }
    return config;
});

export const handleApiError = (error: unknown, fallback: string): never => {
    if (axios.isAxiosError(error) && error.response?.data?.errorMessage) {
        if (error.response.data.errorCode === 9999) {
            throw new ApiError(9999, fallback);
        }
        const data = error.response.data as ErrorDTO;
        throw new ApiError(data.errorCode, data.errorMessage);
    }
    throw new ApiError(-1, fallback);
}

let isRefreshing = false;
let pendingQueue: Array<(token: string | null) => void> = [];

const resolveQueue = (token : string | null) => {
    pendingQueue.forEach((cb) => cb(token));
    pendingQueue = [];
};

finemealsApi.interceptors.response.use(
    (response) => response,
    async (error) => {
        const original = error.config as AxiosRequestConfig & { _retry?: boolean };

        if (error.response?.status !== 401 ||
            original._retry ||
            AUTH_PATHS.some((path) => original.url?.includes(path))
        ) {
            throw error;
        }

        original._retry = true;

        if (isRefreshing) {
            return new Promise((resolve, reject) => {
                pendingQueue.push((token) => {
                    if (token) {
                        original.headers = { ...original.headers, Authorization: `Bearer ${token}` };
                        resolve(finemealsApi(original));
                    } else {
                        reject(error);
                    }
                });
            });
        }

        isRefreshing = true;
        const refreshToken = store.getState().login.user?.refresh;

        if (!refreshToken) {
            isRefreshing = false;
            store.dispatch(clearAuthState());
            globalThis.location.href = '/login';
            throw error;
        }

        try {
            const { data } = await axios.post(
                `${import.meta.env.VITE_API_LOCAL_URL}/auth/refresh-token`,
                { refresh: refreshToken },
                { headers: { 'Content-Type': 'application/json' } }
            );

            store.dispatch(refreshTokenSuccess({ access: data.access, refresh: data.refresh }));
            localStorage.setItem('accessToken', data.access);
            localStorage.setItem('refreshToken', data.refresh);
            resolveQueue(data.access);

            original.headers = { ...original.headers, Authorization: `Bearer ${data.access}` };
            return finemealsApi(original);
        } catch (refreshError) {
            resolveQueue(null);
            localStorage.removeItem('accessToken');
            localStorage.removeItem('refreshToken');
            store.dispatch(clearAuthState())
            globalThis.location.href = '/login';
            throw refreshError;
        } finally {
            isRefreshing = false;
        }
    }
)