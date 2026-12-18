package com.pragma.plazoleta.messaging.application.handler.impl;

import com.pragma.plazoleta.messaging.application.dto.request.SmsRequestDto;
import com.pragma.plazoleta.messaging.application.handler.ISmsHandler;
import com.pragma.plazoleta.messaging.application.mapper.ISmsRequestMapper;
import com.pragma.plazoleta.messaging.domain.api.ISendSmsServicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SmsHandler implements ISmsHandler {

    private final ISendSmsServicePort sendSmsServicePort;
    private final ISmsRequestMapper smsRequestMapper;

    @Override
    public void sendSms(SmsRequestDto requestDto) {
        sendSmsServicePort.sendSms(smsRequestMapper.toSmsMessage(requestDto));
    }
}
