import { call, put, takeLatest } from "redux-saga/effects";
import type { PreferencesDTO } from "../../types/dto/preferences";
import { getPreferencesApi, preferenceUpdateApi } from "../../api/preferencesApi";
import { GET_PREFERENCES_REQUEST, getPreferencesFailure, getPreferencesSuccess, SET_PREFERENCES_REQUEST, setPreferencesFailure, setPreferencesSuccess, type SetPreferencesRequestAction } from "./actions";
import { toErrorDTO } from "../helpers";

function* setPreferencesSaga(action: SetPreferencesRequestAction) {
	try {
		const data: PreferencesDTO = yield call(preferenceUpdateApi, action.payload);
		yield put(setPreferencesSuccess(data));
	} catch (error: unknown) {
		yield put(setPreferencesFailure(toErrorDTO(error)));
	}
}

function* getPreferencesSaga() {
	try {
		const data: PreferencesDTO = yield call(getPreferencesApi);
		yield put(getPreferencesSuccess(data));
	} catch (error: unknown) {
		yield put(getPreferencesFailure(toErrorDTO(error)));
	}
}

export function* watchPreferencesSaga() {
	yield takeLatest(SET_PREFERENCES_REQUEST, setPreferencesSaga);
	yield takeLatest(GET_PREFERENCES_REQUEST, getPreferencesSaga);
}