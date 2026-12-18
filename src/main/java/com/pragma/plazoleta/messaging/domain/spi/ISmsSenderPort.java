package com.pragma.plazoleta.messaging.domain.spi;

import com.pragma.plazoleta.messaging.domain.model.SmsMessage;

public interface ISmsSenderPort {
    void send(SmsMessage message);
}
