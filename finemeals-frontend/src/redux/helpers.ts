import { ApiError } from "../types/apiError";
import type { ErrorDTO } from "../types/dto/error";

export const toErrorDTO = (error: unknown): ErrorDTO => {
    return error instanceof ApiError
        ? { errorCode: error.errorCode, errorMessage: error.errorMessage }
        : { errorCode: -1, errorMessage: 'Please try again later' };
}