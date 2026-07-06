import type { ErrorDTO } from "../../types/dto/error";
import type { RecipeDTO } from "../../types/dto/RecipeDetailsDTO";

export const MEAL_DETAILS_REQUEST = 'MEAL_DETAILS_REQUEST';
export const MEAL_DETAILS_SUCCESS = 'MEAL_DETAILS_SUCCESS';
export const MEAL_DETAILS_FAILURE = 'MEAL_DETAILS_FAILURE';

export const MEAL_DETAILS_CLEAR_ERROR = 'MEAL_DETAILS_CLEAR_ERROR';

export const mealDetailsRequest = (mealId: string) => ({
    type: MEAL_DETAILS_REQUEST,
    payload: mealId
});

export const mealDetailsSuccess = (meal: RecipeDTO) => ({
    type: MEAL_DETAILS_SUCCESS,
    payload: meal
});

export const mealDetailsFailure = (error: ErrorDTO) => ({
    type: MEAL_DETAILS_FAILURE,
    payload: error
});

export const clearMealDetailsError = () => ({
    type: MEAL_DETAILS_CLEAR_ERROR
});

export type MealDetailsRequestAction = ReturnType<typeof mealDetailsRequest>;