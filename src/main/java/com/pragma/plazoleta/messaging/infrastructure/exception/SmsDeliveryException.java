package com.pragma.plazoleta.messaging.infrastructure.exception;

public class SmsDeliveryException extends RuntimeException {
    public SmsDeliveryException(Throwable cause) {
        super("SMS provider could not deliver the message", cause);
    }
}
