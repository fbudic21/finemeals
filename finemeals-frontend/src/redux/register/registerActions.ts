import type { RegisterDTO } from "../../types/dto/auth";
import type { ErrorDTO } from "../../types/dto/error";

export const REGISTER_REQUEST = 'REGISTER_REQUEST';
export const REGISTER_SUCCESS = 'REGISTER_SUCCESS';
export const REGISTER_FAILURE = 'REGISTER_FAILURE';

export const CLEAR_REGISTER_ERROR = 'CLEAR_REGISTER_ERROR';

export const registerRequest = (payload: RegisterDTO ) => ({
    type: REGISTER_REQUEST,
    payload
});

export const registerSuccess = () => ({
    type: REGISTER_SUCCESS
});

export const registerFailure = (error: ErrorDTO) => ({
    type: REGISTER_FAILURE,
    payload: error,
});

export const clearRegisterError = () => ({
    type: CLEAR_REGISTER_ERROR,
});

export type RegisterRequestAction = ReturnType<typeof registerRequest>;