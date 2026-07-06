import type { ErrorDTO } from "../../types/dto/error";

export const DEACTIVATE_ACCOUNT_REQUEST = 'DEACTIVATE_ACCOUNT_REQUEST';
export const DEACTIVATE_ACCOUNT_FAILURE = 'DEACTIVATE_ACCOUNT_FAILURE';

export const deactivateAccountRequest = () => ({
    type: DEACTIVATE_ACCOUNT_REQUEST
});

export const deactivateAccountFailure = (error: ErrorDTO) => ({
    type: DEACTIVATE_ACCOUNT_FAILURE,
    payload: error
});