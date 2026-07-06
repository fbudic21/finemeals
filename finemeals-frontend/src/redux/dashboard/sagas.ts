import { call, put, takeLatest } from "redux-saga/effects";
import { hasUpdatedAfterGenerationApi, updateUserApi, updateUserWeightApi, userApi, userWeightHistoryApi } from "../../api/user";
import { HAS_UPDATED_AFTER_GENERATION_REQUEST, hasUpdatedAfterGenerationFailure, hasUpdatedAfterGenerationSuccess, UPDATE_USER_DETAILS_REQUEST, UPDATE_USER_WEIGHT_REQUEST, updateUserDetailsSuccess, updateUserDetailsFailure, updateUserWeightFailure, updateUserWeightSuccess, USER_REQUEST, userFailure, userSuccess, type UpdateUserDetailsRequestAction, type UpdateUserWeightRequestAction, userWeightHistoryFailure, userWeightHistorySuccess, USER_WEIGHT_HISTORY_REQUEST } from "./actions";
import type { UserDTO, UserWeightHistoryDTO } from "../../types/dto/user";
import type { HasUpdatedAfterGenerationResponseDTO } from "../../types/dto/MealPlanNewDTO";
import { toErrorDTO } from "../helpers";

function* userSaga() {
    try {
        const data: UserDTO = yield call(userApi);
        yield put(userSuccess(data));
    } catch (error: unknown) {
        yield put(userFailure(toErrorDTO(error)));
    }
}

function* updateUserDetailsSaga(action: UpdateUserDetailsRequestAction) {
    try {
        const data: UserDTO = yield call(updateUserApi, action.payload);
        yield put(updateUserDetailsSuccess(data));
    } catch (error: unknown) {
        yield put(updateUserDetailsFailure(toErrorDTO(error)));
    }
}

function* updateUserWeightSaga(action: UpdateUserWeightRequestAction) {
    try {
        const data: UserDTO = yield call(updateUserWeightApi, action.payload);
        yield put(updateUserWeightSuccess(data));
    } catch (error: unknown) {
        yield put(updateUserWeightFailure(toErrorDTO(error)));
    }
}

function* hasUpdatedAfterGenerationSaga() {
    try {
        const data: HasUpdatedAfterGenerationResponseDTO = yield call(hasUpdatedAfterGenerationApi);
        yield put(hasUpdatedAfterGenerationSuccess(data));
    } catch (error: unknown) {
        yield put(hasUpdatedAfterGenerationFailure(toErrorDTO(error)));
    }
}

function* userWeightHistorySaga() {
    try {
        const data: UserWeightHistoryDTO = yield call(userWeightHistoryApi);
        yield put(userWeightHistorySuccess(data));
    } catch (error: unknown) {
        yield put(userWeightHistoryFailure(toErrorDTO(error)));
    }
}

export function* watchDashboardSaga() {
    yield takeLatest(USER_REQUEST, userSaga);
    yield takeLatest(UPDATE_USER_WEIGHT_REQUEST, updateUserWeightSaga);
    yield takeLatest(UPDATE_USER_DETAILS_REQUEST, updateUserDetailsSaga);
    yield takeLatest(USER_WEIGHT_HISTORY_REQUEST, userWeightHistorySaga);
    yield takeLatest(HAS_UPDATED_AFTER_GENERATION_REQUEST, hasUpdatedAfterGenerationSaga);
}