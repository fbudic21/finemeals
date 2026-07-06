import type { AnyAction } from "redux-saga";
import type { ErrorDTO } from "../../types/dto/error";
import type { RecipeDTO } from "../../types/dto/RecipeDetailsDTO";
import { MEAL_DETAILS_CLEAR_ERROR, MEAL_DETAILS_FAILURE, MEAL_DETAILS_REQUEST, MEAL_DETAILS_SUCCESS } from "./action";

interface MealDetailsState {
    mealDetailsLoading: boolean;
    mealDetailsError: ErrorDTO | null;
    meal: RecipeDTO | null;
}

const initialState: MealDetailsState = {
    mealDetailsLoading: false,
    mealDetailsError: null,
    meal: null
};

export const mealDetailsReducer = (state = initialState, action: AnyAction): MealDetailsState => {
    switch(action.type) {
        case MEAL_DETAILS_REQUEST:
            return { ...state, mealDetailsLoading: true, mealDetailsError: null }
        case MEAL_DETAILS_SUCCESS:
            return { ...state, mealDetailsLoading: false, meal: action.payload }
        case MEAL_DETAILS_FAILURE:
            return { ...state, mealDetailsLoading: false, mealDetailsError: action.payload }
        case MEAL_DETAILS_CLEAR_ERROR:
            return { ...state, mealDetailsError: null }
        default: 
            return state;
    }
}