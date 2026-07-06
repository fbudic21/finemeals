import type { ErrorDTO } from "./dto/error";

export class ApiError extends Error implements ErrorDTO {
    errorCode: number;
    errorMessage: string;

    constructor(errorCode: number, errorMessage: string) {
        super(errorMessage);
        this.name = 'ApiError';
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }
}