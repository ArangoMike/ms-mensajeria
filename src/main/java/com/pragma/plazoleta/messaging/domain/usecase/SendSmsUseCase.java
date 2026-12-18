package com.pragma.plazoleta.messaging.domain.usecase;

import com.pragma.plazoleta.messaging.domain.api.ISendSmsServicePort;
import com.pragma.plazoleta.messaging.domain.model.SmsMessage;
import com.pragma.plazoleta.messaging.domain.spi.ISmsSenderPort;

public class SendSmsUseCase implements ISendSmsServicePort {

    private final ISmsSenderPort smsSenderPort;

    public SendSmsUseCase(ISmsSenderPort smsSenderPort) {
        this.smsSenderPort = smsSenderPort;
    }

    @Override
    public void sendSms(SmsMessage message) {
        smsSenderPort.send(message);
    }
}