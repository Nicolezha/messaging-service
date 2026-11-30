package com.pragma.powerup.domain.exception;

public class InvalidSmsDataException extends RuntimeException {
    public InvalidSmsDataException(String message) {
        super(message);
    }
}
