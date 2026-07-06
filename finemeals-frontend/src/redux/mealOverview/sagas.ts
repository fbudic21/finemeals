import { call, put, takeLatest } from "redux-saga/effects";
import { MEAL_OVERVIEW_REQUEST, mealsOverviewFailure, mealsOverviewSuccess, type MealsOverviewRequestAction } from "./action";
import type { MealsOverviewDTO } from "../../types/dto/MealsOverviewDTO";
import { mealsOverviewApi } from "../../api/mealsApi";
import { toErrorDTO } from "../helpers";

function* mealsOverviewSaga(action: MealsOverviewRequestAction) {
    try {
        const data: MealsOverviewDTO = yield call(mealsOverviewApi, action.payload);
        yield put(mealsOverviewSuccess(data, action.payload.cacheKey));
    } catch (error: unknown) {
        yield put(mealsOverviewFailure(toErrorDTO(error)));
    }
}

export function* watchMealsOverviewSaga() {
    yield takeLatest(MEAL_OVERVIEW_REQUEST, mealsOverviewSaga);
}

