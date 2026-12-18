package com.pragma.plazoleta.messaging.infrastructure.out.sns;

import com.pragma.plazoleta.messaging.domain.model.SmsMessage;
import com.pragma.plazoleta.messaging.infrastructure.exception.SmsDeliveryException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.PublishResponse;
import software.amazon.awssdk.services.sns.model.SnsException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SnsSmsSenderAdapterTest {

    @Mock
    private SnsClient snsClient;

    @Test
    void send_withInternationalNumber_publishesTransactionalSms() {
        SnsSmsSenderAdapter adapter = new SnsSmsSenderAdapter(snsClient, "+57", "");
        when(snsClient.publish(any(PublishRequest.class)))
                .thenReturn(PublishResponse.builder().messageId("abc").build());

        adapter.send(new SmsMessage("+573005698325", "Tu pin es 123456"));

        ArgumentCaptor<PublishRequest> captor = ArgumentCaptor.forClass(PublishRequest.class);
        verify(snsClient).publish(captor.capture());
        PublishRequest request = captor.getValue();
        assertThat(request.phoneNumber()).isEqualTo("+573005698325");
        assertThat(request.message()).isEqualTo("Tu pin es 123456");
        assertThat(request.messageAttributes().get("AWS.SNS.SMS.SMSType").stringValue())
                .isEqualTo("Transactional");
        assertThat(request.messageAttributes()).doesNotContainKey("AWS.SNS.SMS.SenderID");
    }

    @Test
    void send_withLocalNumber_addsDefaultCountryCodeAndSenderId() {
        SnsSmsSenderAdapter adapter = new SnsSmsSenderAdapter(snsClient, "+57", "Plazoleta");
        when(snsClient.publish(any(PublishRequest.class)))
                .thenReturn(PublishResponse.builder().messageId("abc").build());

        adapter.send(new SmsMessage("3005698325", "Tu pin es 123456"));

        ArgumentCaptor<PublishRequest> captor = ArgumentCaptor.forClass(PublishRequest.class);
        verify(snsClient).publish(captor.capture());
        assertThat(captor.getValue().phoneNumber()).isEqualTo("+573005698325");
        assertThat(captor.getValue().messageAttributes().get("AWS.SNS.SMS.SenderID").stringValue())
                .isEqualTo("Plazoleta");
    }

    @Test
    void send_whenSnsFails_throwsSmsDeliveryException() {
        SnsSmsSenderAdapter adapter = new SnsSmsSenderAdapter(snsClient, "+57", "");
        when(snsClient.publish(any(PublishRequest.class)))
                .thenThrow(SnsException.builder().message("Throttled").build());
        SmsMessage message = new SmsMessage("+573005698325", "Tu pin es 123456");

        assertThatThrownBy(() -> adapter.send(message))
                .isInstanceOf(SmsDeliveryException.class);
    }
}
