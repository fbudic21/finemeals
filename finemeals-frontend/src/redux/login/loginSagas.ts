import { call, put, takeLatest } from 'redux-saga/effects';
import { loginSuccess, loginFailure, LOGIN_REQUEST, type LoginRequestAction } from './loginActions';
import { loginApi } from '../../api/auth';
import type { LoginResponseDTO } from '../../types/dto/auth';
import { toErrorDTO } from '../helpers';


function* loginSaga(action: LoginRequestAction) {
    try {
        const data: LoginResponseDTO = yield call(loginApi, action.payload);
        localStorage.setItem('accessToken', data.access);
        localStorage.setItem('refreshToken', data.refresh);
        yield put(loginSuccess(data));
    } catch (error: unknown) {
        yield put(loginFailure(toErrorDTO(error)));
    }
}

export function* watchLoginSaga() {
    yield takeLatest(LOGIN_REQUEST, loginSaga);
}