import { call, put, takeLatest } from "redux-saga/effects";
import { CODEBOOKS_REQUEST, codebooksFailure, codebooksSuccess } from "./action";
import type { CodebooksDTO } from "../../types/dto/codebooks";
import { codebooksApi } from "../../api/codebooks";
import { toErrorDTO } from "../helpers";

function* codebooksSaga() {
    try {
        const data: CodebooksDTO = yield call(codebooksApi);
        yield put(codebooksSuccess(data));
    } catch (error: unknown) {
        yield put(codebooksFailure(toErrorDTO(error)));
    }
}

export function* watchCodebooksSaga() {
    yield takeLatest(CODEBOOKS_REQUEST, codebooksSaga);
}