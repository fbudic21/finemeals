export interface LoginRequestDTO {
    username: string,
    password: string
}

export interface LoginResponseDTO {
    userId: number,
    access: string,
    refresh: string
}

export interface RegisterDTO {
    firstName: string;
    lastName: string;
    email: string;
    username: string;
    password: string;
}

export interface ResetPasswordDTO {
    email: string,
    code: string,
    newPassword: string
}