import { call, put, takeLatest } from "redux-saga/effects";
import { GENERATE_MEAL_PLAN_REQUEST, generateMealPlanFailure, generateMealPlanSuccess, MEAL_PLAN_REQUEST, mealPlanFailure, mealPlanSuccess, REPLACE_MEAL_REQUEST, replaceMealFailure, replaceMealSuccess, type ReplaceMealRequestAction } from "./action";
import { generateMealPlanApi, mealPlanApi, replaceMealPlanApi } from "../../api/mealsApi";
import type { FMPlannedMealDTO, FMWeeklyMealPlanDTO } from "../../types/dto/MealPlanNewDTO";
import { hasUpdatedAfterGenerationRequest } from "../dashboard/actions";
import { toErrorDTO } from "../helpers";

function* mealPlanSaga() {
    try {
        const data: FMWeeklyMealPlanDTO = yield call(mealPlanApi);
        yield put(mealPlanSuccess(data));
    } catch (error: unknown) {
        yield put(mealPlanFailure(toErrorDTO(error)));
    }
}

function* replaceMealSaga(action: ReplaceMealRequestAction) {
    try {
        const data: FMPlannedMealDTO = yield call(replaceMealPlanApi, action.payload);
        yield put(replaceMealSuccess({ original: action.payload, newMeal: data }));
    } catch (error: unknown) {
        yield put(replaceMealFailure(toErrorDTO(error)));
    }
}

function* generateMealPlanSaga() {
    try {
        const data: FMWeeklyMealPlanDTO = yield call(generateMealPlanApi);
        yield put(generateMealPlanSuccess(data));
        yield put(hasUpdatedAfterGenerationRequest());
    } catch (error: unknown) {
        yield put(generateMealPlanFailure(toErrorDTO(error)));
    }
}

export function* watchMealPlanSaga() {
    yield takeLatest(MEAL_PLAN_REQUEST, mealPlanSaga);
    yield takeLatest(REPLACE_MEAL_REQUEST, replaceMealSaga);
    yield takeLatest(GENERATE_MEAL_PLAN_REQUEST, generateMealPlanSaga);
}