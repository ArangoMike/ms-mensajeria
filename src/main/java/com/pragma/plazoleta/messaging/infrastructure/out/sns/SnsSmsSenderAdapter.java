package com.pragma.plazoleta.messaging.infrastructure.out.sns;

import com.pragma.plazoleta.messaging.domain.model.SmsMessage;
import com.pragma.plazoleta.messaging.domain.spi.ISmsSenderPort;
import com.pragma.plazoleta.messaging.infrastructure.exception.SmsDeliveryException;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.MessageAttributeValue;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.PublishResponse;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class SnsSmsSenderAdapter implements ISmsSenderPort {

    private static final String SMS_TYPE_ATTRIBUTE = "AWS.SNS.SMS.SMSType";
    private static final String SENDER_ID_ATTRIBUTE = "AWS.SNS.SMS.SenderID";
    private static final String TRANSACTIONAL = "Transactional";
    private static final String STRING_TYPE = "String";
    private static final String INTERNATIONAL_PREFIX = "+";

    private final SnsClient snsClient;
    private final String defaultCountryCode;
    private final String senderId;

    public SnsSmsSenderAdapter(SnsClient snsClient, String defaultCountryCode, String senderId) {
        this.snsClient = snsClient;
        this.defaultCountryCode = defaultCountryCode;
        this.senderId = senderId;
    }

    @Override
    public void send(SmsMessage message) {
        PublishRequest request = PublishRequest.builder()
                .phoneNumber(toE164(message.phoneNumber()))
                .message(message.body())
                .messageAttributes(messageAttributes())
                .build();
        try {
            PublishResponse response = snsClient.publish(request);
            log.info("SMS enviado por SNS, messageId={}", response.messageId());
        } catch (SdkException ex) {
            throw new SmsDeliveryException(ex);
        }
    }

    String toE164(String phoneNumber) {
        if (phoneNumber.startsWith(INTERNATIONAL_PREFIX)) {
            return phoneNumber;
        }
        return defaultCountryCode + phoneNumber;
    }

    private Map<String, MessageAttributeValue> messageAttributes() {
        Map<String, MessageAttributeValue> attributes = new HashMap<>();
        attributes.put(SMS_TYPE_ATTRIBUTE, stringAttribute(TRANSACTIONAL));
        if (senderId != null && !senderId.isBlank()) {
            attributes.put(SENDER_ID_ATTRIBUTE, stringAttribute(senderId));
        }
        return attributes;
    }

    private MessageAttributeValue stringAttribute(String value) {
        return MessageAttributeValue.builder().dataType(STRING_TYPE).stringValue(value).build();
    }
}
