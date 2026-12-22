package com.quattrosalti.shared.exception;

public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super(ApiErrorMessages.INVALID_CREDENTIALS);
    }

}
