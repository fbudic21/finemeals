import type { ResetPasswordDTO } from "../../types/dto/auth";
import type { ErrorDTO } from "../../types/dto/error";

export const SEND_RESET_PASSWORD_EMAIL_REQUEST = 'SEND_RESET_PASSWORD_EMAIL_REQUEST';
export const SEND_RESET_PASSWORD_EMAIL_SUCCESS = 'SEND_RESET_PASSWORD_EMAIL_SUCCESS';
export const SEND_RESET_PASSWORD_EMAIL_FAILURE = 'SEND_RESET_PASSWORD_EMAIL_FAILURE';

export const CLEAR_SEND_SUCCESS = 'CLEAR_SEND_SUCCESS';
export const CLEAR_SEND_RESET_PASSWORD_EMAIL_ERROR = 'CLEAR_SEND_RESET_PASSWORD_EMAIL_ERROR';

export const RESET_PASSWORD_REQUEST = 'RESET_PASSWORD_REQUEST';
export const RESET_PASSWORD_SUCCESS = 'RESET_PASSWORD_SUCCESS';
export const RESET_PASSWORD_FAILURE = 'RESET_PASSWORD_FAILURE';

export const CLEAR_RESET_PASSWORD_SUCCESS = 'CLEAR_RESET_PASSWORD_SUCCESS';
export const CLEAR_RESET_PASSWORD_ERROR = 'CLEAR_RESET_PASSWORD_ERROR';

export const resetPasswordRequest = (payload: ResetPasswordDTO) => ({
    type: RESET_PASSWORD_REQUEST,
    payload: payload
});

export const resetPasswordSuccess = () => ({
    type: RESET_PASSWORD_SUCCESS,
});

export const resetPasswordFailure = (error: ErrorDTO) => ({
    type: RESET_PASSWORD_FAILURE,
    payload: error,
});

export const sendResetPasswordEmailRequest = (email: string) => ({
    type: SEND_RESET_PASSWORD_EMAIL_REQUEST,
    payload: { email },
});

export const sendResetPasswordEmailSuccess = () => ({
    type: SEND_RESET_PASSWORD_EMAIL_SUCCESS,
});

export const sendResetPasswordEmailFailure = (error: ErrorDTO) => ({
    type: SEND_RESET_PASSWORD_EMAIL_FAILURE,
    payload: error,
});

export const clearResetPasswordError = () => ({
    type: CLEAR_RESET_PASSWORD_ERROR,
});

export const clearSendResetPasswordEmailError = () => ({
    type: CLEAR_SEND_RESET_PASSWORD_EMAIL_ERROR,
});

export const clearResetPasswordSuccess = () => ({
    type: CLEAR_RESET_PASSWORD_SUCCESS,
});

export const clearSendSuccess = () => ({
    type: CLEAR_SEND_SUCCESS,
});

export type ResetPasswordRequestAction = ReturnType<typeof resetPasswordRequest>;
export type SendResetPasswordEmailRequestAction = ReturnType<typeof sendResetPasswordEmailRequest>;