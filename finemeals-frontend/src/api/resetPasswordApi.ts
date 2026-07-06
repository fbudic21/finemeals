import { finemealsApi, handleApiError } from "./api"

export const sendResetPasswordEmailApi = async (data: { email: string }): Promise<void> => {
    try {
        await finemealsApi.post('/auth/reset-password/email', data);
    } catch (error: unknown) {
        return handleApiError(error, 'Failed to send reset password email');
    }
}

export const resetPasswordApi = async (data: { email: string, code: string, newPassword: string }): Promise<void> => {
    try {
        await finemealsApi.post('/auth/reset-password/reset', data);
    } catch (error: unknown) {
        return handleApiError(error, 'Failed to reset password');
    }
}
