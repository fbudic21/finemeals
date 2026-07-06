import type { CodebooksDTO } from "../../types/dto/codebooks";
import type { ErrorDTO } from "../../types/dto/error";

export const CODEBOOKS_REQUEST = 'CODEBOOKS_REQUEST';
export const CODEBOOKS_SUCCESS = 'CODEBOOKS_SUCCESS';
export const CODEBOOKS_FAILURE = 'CODEBOOKS_FAILURE';
export const CLEAN_CODEBOOK_ERROR = 'CLEAN_CODEBOOK_ERROR';

export const codebooksRequest = () => ({
    type: CODEBOOKS_REQUEST
});

export const codebooksSuccess = (payload: CodebooksDTO) => ({
    type: CODEBOOKS_SUCCESS,
    payload: payload
});

export const codebooksFailure = (error: ErrorDTO) => ({
    type: CODEBOOKS_FAILURE,
    payload: error
});

export const clearCodebookError = () => ({
    type: CLEAN_CODEBOOK_ERROR
});