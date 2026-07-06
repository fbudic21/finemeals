import type { MealOverviewRequestParams } from "../../types/apiParams";
import type { ErrorDTO } from "../../types/dto/error";
import type { MealsOverviewDTO } from "../../types/dto/MealsOverviewDTO";

export const MEAL_OVERVIEW_REQUEST = 'MEAL_OVERVIEW_REQUEST';
export const MEAL_OVERVIEW_SUCCESS = 'MEAL_OVERVIEW_SUCCESS';
export const MEAL_OVERVIEW_FAILURE = 'MEAL_OVERVIEW_FAILURE';

export const CLEAR_MEAL_OVERVIEW_ERROR = 'CLEAR_MEAL_OVERVIEW_ERROR';

export const mealsOverviewRequest = (payload: MealOverviewRequestParams) => ({
    type: MEAL_OVERVIEW_REQUEST,
    payload: payload
});

export const mealsOverviewSuccess = (meals: MealsOverviewDTO, cacheKey: string) => ({
    type: MEAL_OVERVIEW_SUCCESS,
    payload: { data: meals, cacheKey: cacheKey }
});

export const mealsOverviewFailure = (error: ErrorDTO) => ({
    type: MEAL_OVERVIEW_FAILURE,
    payload: error
});

export const clearMealOverviewError = () => ({
    type: CLEAR_MEAL_OVERVIEW_ERROR
});

export type MealsOverviewRequestAction = ReturnType<typeof mealsOverviewRequest>;