import type { LoginResponseDTO, RegisterDTO, LoginRequestDTO } from "../types/dto/auth";
import { finemealsApi, handleApiError } from "./api";

export const registerApi = async (data: RegisterDTO): Promise<void> => {
    try {
        await finemealsApi.post('/auth/register', data);
    } catch (error: unknown) {
        return handleApiError(error, 'Registration failed');
    }
}

export const loginApi = async (data: LoginRequestDTO): Promise<LoginResponseDTO> => {
    try {
        const response = await finemealsApi.post('/auth/login', data);
        return response.data;
    } catch (error: unknown) {
        return handleApiError(error, 'Login failed');
    }
}