import type { AnyAction } from 'redux-saga';
import { LOGIN_REQUEST, LOGIN_SUCCESS, LOGIN_FAILURE, CLEAR_LOGIN_ERROR, REFRESH_TOKEN_SUCCESS, CLEAR_AUTH_STATE } from './loginActions';
import type { LoginResponseDTO } from '../../types/dto/auth';
import type { ErrorDTO } from '../../types/dto/error';
import { getJWTsFromLocalStorage } from '../../util/jwtUtil';

interface LoginState {
    loading: boolean;
    success: boolean;
    error: ErrorDTO | null;
    user: LoginResponseDTO | null;
}

const initialState: LoginState = {
    loading: false,
    success: false,
    error: null,
    user: getJWTsFromLocalStorage(),
};

export const loginReducer = (state = initialState, action: AnyAction): LoginState => {
    switch (action.type) {
        case LOGIN_REQUEST:
            return { ...state, loading: true, success: false, error: null };
        case LOGIN_SUCCESS:
            return { ...state, loading: false, success: true, user: action.payload };
        case LOGIN_FAILURE:
            return { ...state, loading: false, success: false, error: action.payload };
        case CLEAR_LOGIN_ERROR:
            return { ...state, error: null };
        case REFRESH_TOKEN_SUCCESS:
            return { ...state, user: state.user 
                ? { ...state.user, access: action.payload.access, refresh: action.payload.refresh }
                : null
            };
        case CLEAR_AUTH_STATE:
            return { loading: false, success: false, error: null, user: null };
        default:
            return state;
    }
};