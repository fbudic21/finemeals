import type { AnyAction } from "redux-saga";
import { CLEAR_RESET_PASSWORD_ERROR, CLEAR_RESET_PASSWORD_SUCCESS, CLEAR_SEND_RESET_PASSWORD_EMAIL_ERROR, CLEAR_SEND_SUCCESS, RESET_PASSWORD_FAILURE, RESET_PASSWORD_REQUEST, RESET_PASSWORD_SUCCESS, SEND_RESET_PASSWORD_EMAIL_FAILURE, SEND_RESET_PASSWORD_EMAIL_REQUEST, SEND_RESET_PASSWORD_EMAIL_SUCCESS } from "./resetPasswordActions";
import type { ErrorDTO } from "../../types/dto/error";

interface ResetPasswordState {
    loading: boolean;
    sendSuccess: boolean;
    sendError: string | null;
    resetSuccess: boolean;
    resetError: ErrorDTO | null;
}

const initialState: ResetPasswordState = {
    loading: false,
    sendSuccess: false,
    sendError: null,
    resetSuccess: false,
    resetError: null
};

export const resetPasswordReducer = (state = initialState, action: AnyAction): ResetPasswordState => {
    switch (action.type) {
        case SEND_RESET_PASSWORD_EMAIL_REQUEST:
            return { ...state, loading: true, sendSuccess: false, sendError: null };
        case SEND_RESET_PASSWORD_EMAIL_SUCCESS:
            return { ...state, loading: false, sendSuccess: true, sendError: null };
        case SEND_RESET_PASSWORD_EMAIL_FAILURE:
            return { ...state, loading: false, sendSuccess: false, sendError: action.payload };
        case RESET_PASSWORD_REQUEST:
            return { ...state, loading: true, resetSuccess: false, resetError: null };
        case RESET_PASSWORD_SUCCESS:
            return { ...state, loading: false, resetSuccess: true, resetError: null };
        case RESET_PASSWORD_FAILURE:
            return { ...state, loading: false, resetSuccess: false, resetError: action.payload };
        case CLEAR_RESET_PASSWORD_ERROR:
            return { ...state, resetError: null };
        case CLEAR_SEND_RESET_PASSWORD_EMAIL_ERROR:
            return { ...state, sendError: null };
        case CLEAR_RESET_PASSWORD_SUCCESS:
            return { ...state, resetSuccess: false };
        case CLEAR_SEND_SUCCESS:
            return { ...state, sendSuccess: false };
        default:
            return state;
    }
};