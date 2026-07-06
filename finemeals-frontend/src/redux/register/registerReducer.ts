import type { AnyAction } from "redux-saga";
import { CLEAR_REGISTER_ERROR, REGISTER_FAILURE, REGISTER_REQUEST, REGISTER_SUCCESS } from "./registerActions";
import type { ErrorDTO } from "../../types/dto/error";

interface RegisterState {
    loading: boolean;
    success: boolean;
    error: ErrorDTO | null;
}

const initialState: RegisterState = {
    loading: false,
    success: false,
    error: null
};

export const registerReducer = (state = initialState, action: AnyAction): RegisterState => {
    switch (action.type) {
        case REGISTER_REQUEST:
            return { ...state, loading: true, success: false, error: null };
        case REGISTER_SUCCESS:
            return { ...state, loading: false, success: true };
        case REGISTER_FAILURE:
            return { ...state, loading: false, success: false, error: action.payload };
        case CLEAR_REGISTER_ERROR:
            return { ...state, error: null };
        default:
            return state;
    }
};