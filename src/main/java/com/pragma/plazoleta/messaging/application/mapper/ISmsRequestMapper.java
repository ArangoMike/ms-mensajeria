package com.pragma.plazoleta.messaging.application.mapper;

import com.pragma.plazoleta.messaging.application.dto.request.SmsRequestDto;
import com.pragma.plazoleta.messaging.domain.model.SmsMessage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ISmsRequestMapper {

    @Mapping(target = "body", source = "message")
    SmsMessage toSmsMessage(SmsRequestDto requestDto);
}
