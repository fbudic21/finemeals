package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum FMErrorCodes {

    BAD_REQUEST(HttpStatus.BAD_REQUEST, 1000, "Bad request"),
    NOT_FOUND(HttpStatus.NOT_FOUND, 9998, "Not found"),
    FALLBACK_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, 9999, "Internal server error"),
    NO_USER_BY_ID(HttpStatus.NOT_FOUND, 2000, "User not found by id."),
    NO_USER_BY_USERNAME(HttpStatus.NOT_FOUND, 2001, "User not found by username."),
    USERNAME_ALREADY_EXISTS(HttpStatus.CONFLICT, 2003, "Username already exists."),
    EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, 2004, "Email already exists."),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, 2005, "User not found."),
    WRONG_RESET_PASSWORD_CODE(HttpStatus.FORBIDDEN, 2006, "Wrong password reset code."),
    LOGIN_FAIL(HttpStatus.UNAUTHORIZED, 2007, "Credentials not valid."),
    NO_USER_WEIGHT(HttpStatus.NOT_FOUND, 2008, "Mandatory information not found"),
    MISSING_SEX(HttpStatus.NOT_FOUND, 2009, "Mandatory information not found"),
    NOT_VALID_PREFERENCES(HttpStatus.BAD_REQUEST, 2010, "One of preferences values is not valid"),
    RECIPE_NOT_FOUND(HttpStatus.NOT_FOUND, 2011, "Please try again later"),
    MEAL_TYPE_NOT_VALID(HttpStatus.BAD_REQUEST, 2012, "Please try again later"),
    NO_REPLACEMENT_MEAL(HttpStatus.NOT_FOUND, 2013, "No replacement meal has been found");

    private final HttpStatus httpStatus;
    private final Integer errorCode;
    private final String errorMessage;
}
