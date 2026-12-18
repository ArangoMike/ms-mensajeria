package com.pragma.plazoleta.messaging.infrastructure.configuration;

import com.pragma.plazoleta.messaging.domain.api.ISendSmsServicePort;
import com.pragma.plazoleta.messaging.domain.spi.ISmsSenderPort;
import com.pragma.plazoleta.messaging.domain.usecase.SendSmsUseCase;
import com.pragma.plazoleta.messaging.infrastructure.out.log.LogSmsSenderAdapter;
import com.pragma.plazoleta.messaging.infrastructure.out.sns.SnsSmsSenderAdapter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sns.SnsClient;

@Configuration
@EnableConfigurationProperties(SmsProperties.class)
public class BeanConfiguration {

    private static final String PROVIDER_PROPERTY = "app.sms.provider";

    @Bean
    public ISendSmsServicePort sendSmsServicePort(ISmsSenderPort smsSenderPort) {
        return new SendSmsUseCase(smsSenderPort);
    }

    @Bean(destroyMethod = "close")
    @ConditionalOnProperty(name = PROVIDER_PROPERTY, havingValue = "sns")
    public SnsClient snsClient(SmsProperties smsProperties) {
        return SnsClient.builder()
                .region(Region.of(smsProperties.sns().region()))
                .credentialsProvider(DefaultCredentialsProvider.builder().build())
                .build();
    }

    @Bean
    @ConditionalOnProperty(name = PROVIDER_PROPERTY, havingValue = "sns")
    public ISmsSenderPort snsSmsSenderPort(SnsClient snsClient, SmsProperties smsProperties) {
        return new SnsSmsSenderAdapter(snsClient, smsProperties.defaultCountryCode(),
                smsProperties.sns().senderId());
    }

    @Bean
    @ConditionalOnProperty(name = PROVIDER_PROPERTY, havingValue = "log", matchIfMissing = true)
    public ISmsSenderPort logSmsSenderPort() {
        return new LogSmsSenderAdapter();
    }
}
