import { call, put, takeLatest } from "redux-saga/effects";
import { MEAL_DETAILS_REQUEST, mealDetailsFailure, mealDetailsSuccess, type MealDetailsRequestAction } from "./action";
import type { RecipeDTO } from "../../types/dto/RecipeDetailsDTO";
import { mealDetailsApi } from "../../api/mealsApi";
import { toErrorDTO } from "../helpers";

function* mealDetailsSaga(action: MealDetailsRequestAction) {
    try {
        const data: RecipeDTO = yield call(mealDetailsApi, action.payload);
        yield put(mealDetailsSuccess(data));
    } catch (error: unknown) {
        yield put(mealDetailsFailure(toErrorDTO(error)));
    }
}

export function* watchMealDetailsSaga() {
    yield takeLatest(MEAL_DETAILS_REQUEST, mealDetailsSaga);
}