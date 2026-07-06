import type { AnyAction } from "redux-saga";
import type { ErrorDTO } from "../../types/dto/error";
import { DEACTIVATE_ACCOUNT_FAILURE, DEACTIVATE_ACCOUNT_REQUEST } from "./actions";

interface AccountState {
  loading: boolean;
  error: ErrorDTO | null;
};

const initialState: AccountState = {
  loading: false,
  error: null
}

export const deactivateAccountReducer = (state = initialState, action: AnyAction): AccountState => {
  switch (action.type) {
    case DEACTIVATE_ACCOUNT_REQUEST:
        return { ...state, loading: true, error: null }
    case DEACTIVATE_ACCOUNT_FAILURE:
        return { ...state, loading: false, error: action.payload }
    default:
        return state;
  } 
}