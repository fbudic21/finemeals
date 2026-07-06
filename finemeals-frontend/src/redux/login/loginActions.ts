import type { LoginRequestDTO, LoginResponseDTO } from '../../types/dto/auth';
import type { ErrorDTO } from '../../types/dto/error';

export const LOGIN_REQUEST = 'LOGIN_REQUEST';
export const LOGIN_SUCCESS = 'LOGIN_SUCCESS';
export const LOGIN_FAILURE = 'LOGIN_FAILURE';

export const CLEAR_LOGIN_ERROR = 'CLEAR_LOGIN_ERROR';

export const REFRESH_TOKEN_SUCCESS = 'REFRESH_TOKEN_SUCCESS';

export const CLEAR_AUTH_STATE = 'CLEAR_AUTH_SATATE';

export const loginRequest = (payload: LoginRequestDTO ) => ({
    type: LOGIN_REQUEST,
    payload
});

export const loginSuccess = (payload: LoginResponseDTO) => ({    
    type: LOGIN_SUCCESS,
    payload: payload,
});

export const loginFailure = (error: ErrorDTO) => ({
    type: LOGIN_FAILURE,
    payload: error,
});

export const clearLoginError = () => ({
    type: CLEAR_LOGIN_ERROR,
});

export const refreshTokenSuccess = (payload: { access: string; refresh: string; }) => ({
    type: REFRESH_TOKEN_SUCCESS,
    payload,
});

export const clearAuthState = () => ({
    type: CLEAR_AUTH_STATE
});

export type LoginRequestAction = ReturnType<typeof loginRequest>;