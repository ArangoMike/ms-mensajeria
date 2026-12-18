package com.pragma.plazoleta.messaging.infrastructure.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.sms")
public record SmsProperties(
        String provider,
        String defaultCountryCode,
        Sns sns
) {
    public record Sns(String region, String senderId) {}
}
