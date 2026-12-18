package com.pragma.plazoleta.messaging.infrastructure.exceptionhandler;

import com.pragma.plazoleta.messaging.domain.exception.InvalidSmsMessageException;
import com.pragma.plazoleta.messaging.infrastructure.exception.SmsDeliveryException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import tools.jackson.databind.exc.UnrecognizedPropertyException;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@ControllerAdvice
public class ControllerAdvisor {

    private static final String MESSAGE = "message";

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleUnreadableBody(HttpMessageNotReadableException ex) {
        if (ex.getMostSpecificCause() instanceof UnrecognizedPropertyException unknownProperty) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap(MESSAGE,
                            "El campo '" + unknownProperty.getPropertyName()
                                    + "' no está permitido en esta petición"));
        }
        return ResponseEntity.badRequest()
                .body(Collections.singletonMap(MESSAGE,
                        "El cuerpo de la petición no es válido o tiene campos con un tipo incorrecto"));
    }

    @ExceptionHandler(InvalidSmsMessageException.class)
    public ResponseEntity<Map<String, String>> handleInvalidMessage(InvalidSmsMessageException ex) {
        return ResponseEntity.badRequest().body(Collections.singletonMap(MESSAGE, ex.getMessage()));
    }

    @ExceptionHandler(SmsDeliveryException.class)
    public ResponseEntity<Map<String, String>> handleDeliveryFailure(SmsDeliveryException ex) {
        log.error("Fallo al enviar el SMS", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.singletonMap(MESSAGE,
                        "No fue posible enviar el SMS en este momento, intente de nuevo"));
    }
}
