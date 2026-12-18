package com.pragma.plazoleta.messaging.domain.model;

import com.pragma.plazoleta.messaging.domain.exception.InvalidSmsMessageException;

public record SmsMessage(String phoneNumber, String body) {

    public static final int MAX_BODY_LENGTH = 160;

    public SmsMessage {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new InvalidSmsMessageException("El número de teléfono es obligatorio");
        }
        if (body == null || body.isBlank()) {
            throw new InvalidSmsMessageException("El mensaje es obligatorio");
        }
        if (body.length() > MAX_BODY_LENGTH) {
            throw new InvalidSmsMessageException(
                    "El mensaje no puede superar " + MAX_BODY_LENGTH + " caracteres");
        }
    }
}
