import type { ErrorDTO } from "../../types/dto/error";
import type { FMPlannedMealDTO, FMWeeklyMealPlanDTO, ReplaceMealRequestDTO } from "../../types/dto/MealPlanNewDTO";

export const MEAL_PLAN_REQUEST = 'MEAL_PLAN_REQUEST';
export const MEAL_PLAN_SUCCESS = 'MEAL_PLAN_SUCCESS';
export const MEAL_PLAN_FAILURE = 'MEAL_PLAN_FAILURE';

export const REPLACE_MEAL_REQUEST = 'REPLACE_MEAL_REQUEST';
export const REPLACE_MEAL_SUCCESS = 'REPLACE_MEAL_SUCCESS';
export const REPLACE_MEAL_FAILURE = 'REPLACE_MEAL_FAILURE';

export const GENERATE_MEAL_PLAN_REQUEST = 'GENERATE_MEAL_PLAN_REQUEST';
export const GENERATE_MEAL_PLAN_SUCCESS = 'GENERATE_MEAL_PLAN_SUCCESS';
export const GENERATE_MEAL_PLAN_FAILURE = 'GENERATE_MEAL_PLAN_FAILURE';

export const MEAL_PLAN_CLEAR_ERROR = 'MEAL_PLAN_CLEAR_ERROR';

export const mealPlanRequest = () => ({
    type: MEAL_PLAN_REQUEST,
});

export const mealPlanSuccess = (payload: FMWeeklyMealPlanDTO | null) => ({
    type: MEAL_PLAN_SUCCESS,
    payload: payload
});

export const mealPlanFailure = (error: ErrorDTO) => ({
    type: MEAL_PLAN_FAILURE,
    payload: error
});

export const replaceMealRequest = (payload: ReplaceMealRequestDTO) => ({
    type: REPLACE_MEAL_REQUEST,
    payload: payload
});

export const replaceMealSuccess = (payload: { original: ReplaceMealRequestDTO; newMeal: FMPlannedMealDTO }) => ({
    type: REPLACE_MEAL_SUCCESS,
    payload: payload
});

export const replaceMealFailure = (error: ErrorDTO) => ({
    type: REPLACE_MEAL_FAILURE,
    payload: error
});

export const generateMealPlanRequest = () => ({
    type: GENERATE_MEAL_PLAN_REQUEST
});

export const generateMealPlanSuccess = (payload: FMWeeklyMealPlanDTO | null) => ({
    type: GENERATE_MEAL_PLAN_SUCCESS,
    payload: payload
});

export const generateMealPlanFailure = (error: ErrorDTO) => ({
    type: GENERATE_MEAL_PLAN_FAILURE,
    payload: error
});

export const mealPlanClearError = () => ({
    type: MEAL_PLAN_CLEAR_ERROR,
});

export type ReplaceMealRequestAction = ReturnType<typeof replaceMealRequest>;