package com.pragma.plazoleta.messaging.infrastructure.out.log;

import com.pragma.plazoleta.messaging.domain.model.SmsMessage;
import com.pragma.plazoleta.messaging.domain.spi.ISmsSenderPort;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LogSmsSenderAdapter implements ISmsSenderPort {

    @Override
    public void send(SmsMessage message) {
        log.info("SMS simulado a {}: {}", message.phoneNumber(), message.body());
    }
}
