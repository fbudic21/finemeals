import { call, put, takeLatest } from "redux-saga/effects";
import { RESET_PASSWORD_REQUEST, resetPasswordFailure, resetPasswordSuccess, SEND_RESET_PASSWORD_EMAIL_REQUEST, sendResetPasswordEmailFailure, sendResetPasswordEmailSuccess, type ResetPasswordRequestAction, type SendResetPasswordEmailRequestAction } from "./resetPasswordActions";
import { resetPasswordApi, sendResetPasswordEmailApi } from "../../api/resetPasswordApi";
import { toErrorDTO } from "../helpers";

function* sendResetPasswordEmailSaga(action: SendResetPasswordEmailRequestAction) {

    try {
        yield call(sendResetPasswordEmailApi, action.payload);
        yield put(sendResetPasswordEmailSuccess());
    } catch (error: unknown) {
        yield put(sendResetPasswordEmailFailure(toErrorDTO(error)));
    }
}

function* resetPasswordSaga(action: ResetPasswordRequestAction) {
    try {
        yield call(resetPasswordApi, action.payload);
        yield put(resetPasswordSuccess());
    } catch (error: unknown) {
        yield put(resetPasswordFailure(toErrorDTO(error)));
    }
}

export function* watchResetPasswordSaga() {
    yield takeLatest(SEND_RESET_PASSWORD_EMAIL_REQUEST, sendResetPasswordEmailSaga);
    yield takeLatest(RESET_PASSWORD_REQUEST, resetPasswordSaga);
}