import type { AnyAction } from "redux-saga";
import type { ErrorDTO } from "../../types/dto/error";
import { GENERATE_MEAL_PLAN_FAILURE, GENERATE_MEAL_PLAN_REQUEST, GENERATE_MEAL_PLAN_SUCCESS, MEAL_PLAN_FAILURE, MEAL_PLAN_REQUEST, MEAL_PLAN_SUCCESS, REPLACE_MEAL_FAILURE, REPLACE_MEAL_REQUEST, REPLACE_MEAL_SUCCESS } from "./action";
import type { FMWeeklyMealPlanDTO } from "../../types/dto/MealPlanNewDTO";
import { replaceMealInPlan } from "../../util/mealPlanHelpers";

interface MealPlanState {
    replaceMealLoading: boolean,
    mealPlanLoading: boolean,
    mealPlanError: ErrorDTO | null,
    mealPlan: FMWeeklyMealPlanDTO | null
}

const initialState: MealPlanState = {
    replaceMealLoading: false,
    mealPlanLoading: false,
    mealPlanError: null,
    mealPlan: null
}

export const mealPlanReducer = (state = initialState, action: AnyAction): MealPlanState => {
    switch (action.type) {
        case MEAL_PLAN_REQUEST:
            return { ...state, mealPlanLoading: true, mealPlanError: null }
        case MEAL_PLAN_SUCCESS:
            return { ...state, mealPlanLoading: false, mealPlan: action.payload }
        case MEAL_PLAN_FAILURE:
            return { ...state, mealPlanLoading: false, mealPlanError: action.payload }
        case REPLACE_MEAL_REQUEST:
            return { ...state, replaceMealLoading: true, mealPlanError: null }
        case REPLACE_MEAL_SUCCESS: {
            const { original, newMeal } = action.payload;
            return {
                ...state, replaceMealLoading: false,
                mealPlan: state.mealPlan
                    ? replaceMealInPlan(state.mealPlan, original, newMeal)
                    : state.mealPlan
            }
        }
        case REPLACE_MEAL_FAILURE:
            return { ...state, replaceMealLoading: false, mealPlanError: action.payload }
        case GENERATE_MEAL_PLAN_REQUEST:
            return { ...state, mealPlanLoading: true, mealPlanError: null }
        case GENERATE_MEAL_PLAN_SUCCESS:
            return { ...state, mealPlanLoading: false, mealPlan: action.payload }
        case GENERATE_MEAL_PLAN_FAILURE:
            return { ...state, mealPlanLoading: false, mealPlanError: action.payload }
        default:
            return state;
    }
}