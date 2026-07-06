import { call, put, takeLatest } from "redux-saga/effects";
import { REGISTER_REQUEST, registerFailure, registerSuccess, type RegisterRequestAction } from "./registerActions";
import { registerApi } from "../../api/auth";
import { toErrorDTO } from "../helpers";

function* registerSaga(action: RegisterRequestAction) {
    try {
        yield call(registerApi, action.payload);
        yield put(registerSuccess());
    } catch (error: unknown) {
        yield put(registerFailure(toErrorDTO(error)));
    }
}

export function* watchRegisterSaga() {
    yield takeLatest(REGISTER_REQUEST, registerSaga);
}