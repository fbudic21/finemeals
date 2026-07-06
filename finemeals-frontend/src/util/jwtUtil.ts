import type { LoginResponseDTO } from "../types/dto/auth";

export const getJWTsFromLocalStorage = (): LoginResponseDTO | null => {
    const access = localStorage.getItem('accessToken');
    const refresh = localStorage.getItem('refreshToken');
    if (!access || !refresh) return null;
    return { access, refresh } as LoginResponseDTO;
};