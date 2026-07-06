import { call, put, takeLatest } from "redux-saga/effects";
import { clearAuthState } from "../login/loginActions";
import { DEACTIVATE_ACCOUNT_REQUEST, deactivateAccountFailure } from "./actions";
import { toErrorDTO } from "../helpers";
import { deactivateAccountApi } from "../../api/user";

function* deactivateAccountSaga() {
    try {
        yield call(deactivateAccountApi);
        yield put(clearAuthState());
    } catch (error: unknown) {
        yield put(deactivateAccountFailure(toErrorDTO(error)));
    }
}

export function* watchDeactivateAccountSaga() {
    yield takeLatest(DEACTIVATE_ACCOUNT_REQUEST, deactivateAccountSaga);
}
