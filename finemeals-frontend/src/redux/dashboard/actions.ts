import type { ErrorDTO } from "../../types/dto/error";
import type { HasUpdatedAfterGenerationResponseDTO } from "../../types/dto/MealPlanNewDTO";
import type { UpdateUserDetailsRequestDTO, UpdateUserWeightRequestDTO, UserDTO, UserWeightHistoryDTO } from "../../types/dto/user";

export const USER_REQUEST = 'USER_REQUEST';
export const USER_SUCCESS = 'USER_SUCCESS';
export const USER_FAILURE = 'USER_FAILURE';

export const UPDATE_USER_DETAILS_REQUEST = 'UPDATE_USER_DETAILS_REQUEST';
export const UPDATE_USER_DETAILS_SUCCESS = 'UPDATE_USER_DETAILS_SUCCESS';
export const UPDATE_USER_DETAILS_FAILURE = 'UPDATE_USER_DETAILS_FAILURE';

export const UPDATE_USER_WEIGHT_REQUEST = 'UPDATE_USER_WEIGHT_REQUEST';
export const UPDATE_USER_WEIGHT_SUCCESS = 'UPDATE_USER_WEIGHT_SUCCESS';
export const UPDATE_USER_WEIGHT_FAILURE = 'UPDATE_USER_WEIGHT_FAILURE';

export const HAS_UPDATED_AFTER_GENERATION_REQUEST = 'HAS_UPDATED_AFTER_GENERATION_REQUEST';
export const HAS_UPDATED_AFTER_GENERATION_SUCCESS = 'HAS_UPDATED_AFTER_GENERATION_SUCCESS';
export const HAS_UPDATED_AFTER_GENERATION_FAILURE = 'HAS_UPDATED_AFTER_GENERATION_FAILURE';

export const USER_WEIGHT_HISTORY_REQUEST = 'USER_WEIGHT_HISTORY_REQUEST';
export const USER_WEIGHT_HISTORY_SUCCESS = 'USER_WEIGHT_HISTORY_SUCCESS';
export const USER_WEIGHT_HISTORY_FAILURE = 'USER_WEIGHT_HISTORY_FAILURE';

export const CLEAR_USER_SUCCESS_MESSAGES = 'CLEAR_USER_SUCCESS_MESSAGES';
export const CLEAR_USER_ERROR = 'CLEAR_USER_ERROR';

export const userRequest = () => ({
    type: USER_REQUEST,
});

export const userSuccess = (user: UserDTO) => ({
    type: USER_SUCCESS,
    payload: user
});

export const userFailure = (error: ErrorDTO) => ({
    type: USER_FAILURE,
    payload: error
});

export const updateUserDetailsRequest = (payload: UpdateUserDetailsRequestDTO) => ({
    type: UPDATE_USER_DETAILS_REQUEST,
    payload: payload
});

export const updateUserDetailsSuccess = (user: UserDTO) => ({
    type: UPDATE_USER_DETAILS_SUCCESS,
    payload: user
});

export const updateUserDetailsFailure = (error: ErrorDTO) => ({
    type: UPDATE_USER_DETAILS_FAILURE,
    payload: error
});

export const updateUserWeightRequest = (payload: UpdateUserWeightRequestDTO) => ({
    type: UPDATE_USER_WEIGHT_REQUEST,
    payload: payload
});

export const updateUserWeightSuccess = (user: UserDTO) => ({
    type: UPDATE_USER_WEIGHT_SUCCESS,
    payload: user
});

export const updateUserWeightFailure = (error: ErrorDTO) => ({
    type: UPDATE_USER_WEIGHT_FAILURE,
    payload: error
});


export const hasUpdatedAfterGenerationRequest = () => ({
    type: HAS_UPDATED_AFTER_GENERATION_REQUEST
});

export const hasUpdatedAfterGenerationSuccess = (payload: HasUpdatedAfterGenerationResponseDTO) => ({
    type: HAS_UPDATED_AFTER_GENERATION_SUCCESS,
    payload: payload
});

export const hasUpdatedAfterGenerationFailure = (error: ErrorDTO) => ({
    type: HAS_UPDATED_AFTER_GENERATION_FAILURE,
    payload: error
});

export const userWeightHistoryRequest = () => ({
    type: USER_WEIGHT_HISTORY_REQUEST
});

export const userWeightHistorySuccess = (payload: UserWeightHistoryDTO) => ({
    type: USER_WEIGHT_HISTORY_SUCCESS,
    payload: payload
});

export const userWeightHistoryFailure = (error: ErrorDTO) => ({
    type: USER_WEIGHT_HISTORY_FAILURE,
    payload: error
});

export const clearUserSuccessMessages = () => ({
    type: CLEAR_USER_SUCCESS_MESSAGES
});

export const clearUserError = () => ({
    type: CLEAR_USER_ERROR
});

export type UpdateUserDetailsRequestAction = ReturnType<typeof updateUserDetailsRequest>;
export type UpdateUserWeightRequestAction = ReturnType<typeof updateUserWeightRequest>;