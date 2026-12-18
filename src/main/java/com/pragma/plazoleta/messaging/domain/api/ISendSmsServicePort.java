package com.pragma.plazoleta.messaging.domain.api;

import com.pragma.plazoleta.messaging.domain.model.SmsMessage;

public interface ISendSmsServicePort {
    void sendSms(SmsMessage message);
}
