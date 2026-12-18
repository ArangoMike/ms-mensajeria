package com.pragma.plazoleta.messaging.domain.exception;

public class InvalidSmsMessageException extends DomainException {
    public InvalidSmsMessageException(String message) {
        super(message);
    }
}