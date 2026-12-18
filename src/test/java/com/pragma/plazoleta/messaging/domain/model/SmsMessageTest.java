package com.pragma.plazoleta.messaging.domain.model;

import com.pragma.plazoleta.messaging.domain.exception.InvalidSmsMessageException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SmsMessageTest {

    @Test
    void create_withValidData_keepsValues() {
        SmsMessage message = new SmsMessage("+573005698325", "Tu pedido está listo");

        assertThat(message.phoneNumber()).isEqualTo("+573005698325");
        assertThat(message.body()).isEqualTo("Tu pedido está listo");
    }

    @Test
    void create_withBlankPhone_throwsException() {
        assertThatThrownBy(() -> new SmsMessage(" ", "Hola"))
                .isInstanceOf(InvalidSmsMessageException.class)
                .hasMessage("El número de teléfono es obligatorio");
    }

    @Test
    void create_withNullBody_throwsException() {
        assertThatThrownBy(() -> new SmsMessage("+573005698325", null))
                .isInstanceOf(InvalidSmsMessageException.class)
                .hasMessage("El mensaje es obligatorio");
    }

    @Test
    void create_withBodyLongerThanLimit_throwsException() {
        String longBody = "a".repeat(SmsMessage.MAX_BODY_LENGTH + 1);

        assertThatThrownBy(() -> new SmsMessage("+573005698325", longBody))
                .isInstanceOf(InvalidSmsMessageException.class)
                .hasMessage("El mensaje no puede superar 160 caracteres");
    }
}
