package com.pragma.plazoleta.messaging.application.handler;

import com.pragma.plazoleta.messaging.application.dto.request.SmsRequestDto;

public interface ISmsHandler {
    void sendSms(SmsRequestDto requestDto);
}