import type { CodebooksDTO } from "../../types/dto/codebooks";
import type { AnyAction } from "redux-saga";
import { CLEAN_CODEBOOK_ERROR, CODEBOOKS_FAILURE, CODEBOOKS_REQUEST, CODEBOOKS_SUCCESS } from "./action";
import type { ErrorDTO } from "../../types/dto/error";

interface CodebooksState {
    codebookLoading: boolean,
    codebookError: ErrorDTO | null,
    codebooks: CodebooksDTO | null
}

const initialState: CodebooksState = {
    codebookLoading: false,
    codebookError: null,
    codebooks: null
}

export const codebooksReducer = (state = initialState, action: AnyAction): CodebooksState => {
    switch(action.type) {
        case CODEBOOKS_REQUEST:
            return { ...state, codebookLoading: true, codebookError: null }
        case CODEBOOKS_SUCCESS:
            return { ...state, codebookLoading: false, codebooks: action.payload }
        case CODEBOOKS_FAILURE:
            return { ...state, codebookLoading: false, codebookError: action.payload }
        case CLEAN_CODEBOOK_ERROR:
            return { ...state, codebookError: null }
        default:
            return state;
    }
}