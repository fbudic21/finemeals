import type { AnyAction } from "redux-saga";
import type { ErrorDTO } from "../../types/dto/error";
import type { PreferencesDTO } from "../../types/dto/preferences";
import { CLEAR_PREFERENCES_ERROR, CLEAR_PREFERENCES_SUCCESS_MESSAGE, GET_PREFERENCES_FAILURE, GET_PREFERENCES_REQUEST, GET_PREFERENCES_SUCCESS, SET_PREFERENCES_FAILURE, SET_PREFERENCES_REQUEST, SET_PREFERENCES_SUCCESS } from "./actions";

interface PreferencesState {
    preferencesLoading: boolean,
    preferencesError: ErrorDTO | null;
    preferences: PreferencesDTO | null,
    showPreferencesSaveSuccessMessage: boolean;
}

const initialState: PreferencesState = {
    preferencesLoading: false,
    preferencesError: null,
    preferences: null,
    showPreferencesSaveSuccessMessage: false
}

export const preferencesReducer = (state = initialState, action: AnyAction): PreferencesState => {
    switch (action.type) {
        case SET_PREFERENCES_REQUEST:
            return { ...state, preferencesLoading: true, preferencesError: null, showPreferencesSaveSuccessMessage: false }
        case SET_PREFERENCES_SUCCESS:
            return { ...state, preferencesLoading: false, preferences: action.payload, showPreferencesSaveSuccessMessage: true }
        case SET_PREFERENCES_FAILURE:
            return { ...state, preferencesLoading: false, preferencesError: action.payload }
        case GET_PREFERENCES_REQUEST:
            return { ...state, preferencesLoading: true, preferencesError: null }
        case GET_PREFERENCES_SUCCESS:
            return { ...state, preferencesLoading: false, preferences: action.payload }
        case GET_PREFERENCES_FAILURE:
            return { ...state, preferencesLoading: false, preferencesError: action.payload }
        case CLEAR_PREFERENCES_SUCCESS_MESSAGE:
            return { ...state, showPreferencesSaveSuccessMessage: false }
        case CLEAR_PREFERENCES_ERROR:
            return { ...state, preferencesError: null }
        default:
            return state;
    }
}