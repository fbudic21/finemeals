import type { ErrorDTO } from "../../types/dto/error";
import type { PreferencesDTO } from "../../types/dto/preferences";

export const SET_PREFERENCES_REQUEST = 'SET_PREFERENCES_REQUEST';
export const SET_PREFERENCES_SUCCESS = 'SET_PREFERENCES_SUCCESS';
export const SET_PREFERENCES_FAILURE = 'SET_PREFERENCES_FAILURE';

export const GET_PREFERENCES_REQUEST = 'GET_PREFERENCES_REQUEST';
export const GET_PREFERENCES_SUCCESS = 'GET_PREFERENCES_SUCCESS';
export const GET_PREFERENCES_FAILURE = 'GET_PREFERENCES_FAILURE';

export const CLEAR_PREFERENCES_SUCCESS_MESSAGE = 'CLEAR_PREFERENCES_SUCCESS_MESSAGE';
export const CLEAR_PREFERENCES_ERROR = 'CLEAR_PREFERENCES_ERROR';

export const setPreferencesRequest = (preferences: PreferencesDTO) => ({
    type: SET_PREFERENCES_REQUEST,
    payload: preferences
});

export const setPreferencesSuccess = (data: PreferencesDTO) => ({
    type: SET_PREFERENCES_SUCCESS,
    payload: data ?? null
});

export const setPreferencesFailure = (error: ErrorDTO) => ({
    type: SET_PREFERENCES_FAILURE,
    payload: error
});

export const getPreferencesRequest = () => ({
    type: GET_PREFERENCES_REQUEST
});

export const getPreferencesSuccess = (data: PreferencesDTO) => ({
    type: GET_PREFERENCES_SUCCESS,
    payload: data ?? null
});

export const getPreferencesFailure = (error: ErrorDTO) => ({
    type: GET_PREFERENCES_FAILURE,
    payload: error
});

export const clearPreferencesSuccessMessage = () => ({
    type: CLEAR_PREFERENCES_SUCCESS_MESSAGE
});

export const clearPreferencesError = () => ({
    type: CLEAR_PREFERENCES_ERROR
});

export type SetPreferencesRequestAction = ReturnType<typeof setPreferencesRequest>;