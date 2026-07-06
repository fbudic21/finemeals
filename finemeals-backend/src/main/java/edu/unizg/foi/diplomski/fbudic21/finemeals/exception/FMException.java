package edu.unizg.foi.diplomski.fbudic21.finemeals.exception;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.FMErrorCodes;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class FMException extends RuntimeException {
    private final HttpStatus httpStatus;
    private final String errorMessage;
    private final Integer errorCode;

    public FMException(FMErrorCodes errorCode) {
        super(errorCode.getErrorMessage());

        this.httpStatus = errorCode.getHttpStatus();
        this.errorCode = errorCode.getErrorCode();
        this.errorMessage = errorCode.getErrorMessage();
    }
}
