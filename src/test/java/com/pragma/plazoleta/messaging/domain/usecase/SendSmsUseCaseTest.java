package com.pragma.plazoleta.messaging.domain.usecase;

import com.pragma.plazoleta.messaging.domain.model.SmsMessage;
import com.pragma.plazoleta.messaging.domain.spi.ISmsSenderPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SendSmsUseCaseTest {

    @Mock
    private ISmsSenderPort smsSenderPort;

    @InjectMocks
    private SendSmsUseCase sendSmsUseCase;

    @Test
    void sendSms_delegatesToSenderPort() {
        SmsMessage message = new SmsMessage("+573005698325", "Tu pedido está listo");

        sendSmsUseCase.sendSms(message);

        verify(smsSenderPort).send(message);
    }
}
