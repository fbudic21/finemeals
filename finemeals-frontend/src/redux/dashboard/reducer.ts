import type { AnyAction } from "redux-saga";
import type { ErrorDTO } from "../../types/dto/error";
import type { UserDTO, UserWeightHistoryDTO } from "../../types/dto/user";
import { CLEAR_USER_SUCCESS_MESSAGES, CLEAR_USER_ERROR, HAS_UPDATED_AFTER_GENERATION_FAILURE, HAS_UPDATED_AFTER_GENERATION_REQUEST, HAS_UPDATED_AFTER_GENERATION_SUCCESS, UPDATE_USER_DETAILS_FAILURE, UPDATE_USER_DETAILS_REQUEST, UPDATE_USER_DETAILS_SUCCESS, UPDATE_USER_WEIGHT_FAILURE, UPDATE_USER_WEIGHT_REQUEST, UPDATE_USER_WEIGHT_SUCCESS, USER_FAILURE, USER_REQUEST, USER_SUCCESS, USER_WEIGHT_HISTORY_REQUEST, USER_WEIGHT_HISTORY_SUCCESS, USER_WEIGHT_HISTORY_FAILURE } from "./actions";
import type { HasUpdatedAfterGenerationResponseDTO } from "../../types/dto/MealPlanNewDTO";

interface DashboardState {
  loading: boolean,
  error: ErrorDTO | null,
  user: UserDTO | null,
  hasUpdatedAfterGeneration: HasUpdatedAfterGenerationResponseDTO | null,
  showDetailsSavedMessage: boolean;
  showLoggedUserWeightMessage: boolean;
  userWeightHistory: UserWeightHistoryDTO | null;
}

const initialState: DashboardState = {
  loading: false,
  error: null,
  user: null,
  hasUpdatedAfterGeneration: null,
  showDetailsSavedMessage: false,
  showLoggedUserWeightMessage: false,
  userWeightHistory: null
}

export const dashboardReducer = (state = initialState, action: AnyAction): DashboardState => {
  switch (action.type) {
    case USER_REQUEST:
      return { ...state, loading: true, error: null }
    case USER_SUCCESS:
      return { ...state, loading: false, user: action.payload };
    case USER_FAILURE:
      return { ...state, loading: false, error: action.payload };
    case UPDATE_USER_DETAILS_REQUEST:
      return { ...state, loading: true, error: null, showDetailsSavedMessage: false };
    case UPDATE_USER_DETAILS_SUCCESS:
      return { ...state, loading: false, user: action.payload, showDetailsSavedMessage: true };
    case UPDATE_USER_DETAILS_FAILURE:
      return { ...state, loading: false, error: action.payload };
    case UPDATE_USER_WEIGHT_REQUEST:
      return { ...state, loading: true, error: null, showLoggedUserWeightMessage: false }
    case UPDATE_USER_WEIGHT_SUCCESS:
      return { ...state, loading: false, user: action.payload, showLoggedUserWeightMessage: true }
    case UPDATE_USER_WEIGHT_FAILURE:
      return { ...state, loading: false, error: action.payload }
    case CLEAR_USER_ERROR:
      return { ...state, error: null }
    case HAS_UPDATED_AFTER_GENERATION_REQUEST:
        return { ...state, loading: true, error: null}
    case HAS_UPDATED_AFTER_GENERATION_SUCCESS:
        return { ...state, loading: false, hasUpdatedAfterGeneration: action.payload }
    case HAS_UPDATED_AFTER_GENERATION_FAILURE:
        return { ...state, loading: false, error: action.payload }
    case CLEAR_USER_SUCCESS_MESSAGES:
        return { ...state, showLoggedUserWeightMessage: false, showDetailsSavedMessage: false }
    case USER_WEIGHT_HISTORY_REQUEST:
        return { ...state, loading: true, error: null }
    case USER_WEIGHT_HISTORY_SUCCESS:
        return { ...state, loading: false, userWeightHistory: action.payload }
    case USER_WEIGHT_HISTORY_FAILURE:
        return { ...state, loading: false, error: action.payload }
    default:
      return state;
  }
}