package edu.unizg.foi.diplomski.fbudic21.finemeals.exception;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMErrorResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.FMErrorCodes;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.nio.file.AccessDeniedException;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class FMExceptionHandler {

    @ExceptionHandler(FMException.class)
    public ResponseEntity<@NonNull FMErrorResponseDTO> handleFMException(FMException ex) {
        FMErrorResponseDTO response = new FMErrorResponseDTO(
                ex.getErrorCode(),
                ex.getErrorMessage()
        );

        return ResponseEntity.status(ex.getHttpStatus()).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<@NonNull FMErrorResponseDTO> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining(","));

        FMErrorResponseDTO response = new FMErrorResponseDTO(
                FMErrorCodes.BAD_REQUEST.getErrorCode(),
                FMErrorCodes.BAD_REQUEST.getErrorMessage() + ", " + message
        );

        return ResponseEntity.status(FMErrorCodes.BAD_REQUEST.getHttpStatus()).body(response);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<@NonNull FMErrorResponseDTO> handleNotReadable() {
        FMErrorResponseDTO response = new FMErrorResponseDTO(
                FMErrorCodes.BAD_REQUEST.getErrorCode(),
                FMErrorCodes.BAD_REQUEST.getErrorMessage()
        );

        return ResponseEntity.status(FMErrorCodes.BAD_REQUEST.getHttpStatus()).body(response);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<@NonNull FMErrorResponseDTO> handleNotFound() {
        FMErrorResponseDTO response = new FMErrorResponseDTO(
                FMErrorCodes.NOT_FOUND.getErrorCode(),
                FMErrorCodes.NOT_FOUND.getErrorMessage()
        );

        return ResponseEntity.status(FMErrorCodes.NOT_FOUND.getHttpStatus()).body(response);
    }

    @ExceptionHandler({
            AuthenticationException.class, AccessDeniedException.class,
            MalformedJwtException.class, SignatureException.class,
            ExpiredJwtException.class
    })
    public ResponseEntity<@NonNull FMErrorResponseDTO> handleSecurity(RuntimeException ex) {
        throw ex;
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<@NonNull FMErrorResponseDTO> handleFallback(Exception ex) {
        log.error("FMExceptionHandler.handleFallback: ", ex);

        FMErrorResponseDTO response = new FMErrorResponseDTO(
                FMErrorCodes.FALLBACK_ERROR.getErrorCode(),
                FMErrorCodes.FALLBACK_ERROR.getErrorMessage()
        );

        return ResponseEntity.status(FMErrorCodes.FALLBACK_ERROR.getHttpStatus()).body(response);
    }
}
