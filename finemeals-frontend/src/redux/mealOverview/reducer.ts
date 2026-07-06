import type { AnyAction } from "redux-saga";
import type { ErrorDTO } from "../../types/dto/error";
import type { MealsOverviewDTO } from "../../types/dto/MealsOverviewDTO";
import { CLEAR_MEAL_OVERVIEW_ERROR, MEAL_OVERVIEW_FAILURE, MEAL_OVERVIEW_REQUEST, MEAL_OVERVIEW_SUCCESS } from "./action";

interface MealsOverviewState {
    mealsOverviewLoading: boolean,
    mealsOverviewError: ErrorDTO | null,
    meals: MealsOverviewDTO | null,
    cache: Record<string, MealsOverviewDTO>
}

const initialState: MealsOverviewState = {
    mealsOverviewLoading: false,
    mealsOverviewError: null,
    meals: null,
    cache: {}
}

export const mealsOverviewReducer = (state = initialState, action: AnyAction): MealsOverviewState => {
    switch(action.type) {
        case MEAL_OVERVIEW_REQUEST:
            return { ...state, mealsOverviewLoading: true, mealsOverviewError: null }
        case MEAL_OVERVIEW_SUCCESS:
            return { 
                ...state, 
                mealsOverviewLoading: false, 
                meals: action.payload.data,
                cache: {
                    ...state.cache,
                    [action.payload.cacheKey]: action.payload.data
                } 
            }
        case MEAL_OVERVIEW_FAILURE:
            return { ...state, mealsOverviewLoading: false, mealsOverviewError: action.payload }
        case CLEAR_MEAL_OVERVIEW_ERROR:
            return { ...state, mealsOverviewError: null }
        default:
            return state;
    }
}