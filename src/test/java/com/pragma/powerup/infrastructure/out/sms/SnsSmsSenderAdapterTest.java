package com.pragma.powerup.infrastructure.out.sms;

import com.pragma.powerup.domain.exception.SmsDeliveryException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.PublishResponse;
import software.amazon.awssdk.services.sns.model.SnsException;

import static com.pragma.powerup.domain.util.SmsConstants.SMS_DELIVERY_FAILED_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SnsSmsSenderAdapterTest {

    private static final String PHONE = "+573001234567";
    private static final String MESSAGE = "Your order is ready. Your pickup PIN is: 123456";

    @Mock
    private SnsClient snsClient;

    @InjectMocks
    private SnsSmsSenderAdapter snsSmsSenderAdapter;

    @Test
    void sendShouldPublishTransactionalSmsThroughSnsClient() {
        when(snsClient.publish(any(PublishRequest.class)))
                .thenReturn(PublishResponse.builder().messageId("msg-123").build());

        snsSmsSenderAdapter.send(PHONE, MESSAGE);

        ArgumentCaptor<PublishRequest> captor = ArgumentCaptor.forClass(PublishRequest.class);
        verify(snsClient).publish(captor.capture());
        PublishRequest sent = captor.getValue();
        assertEquals(PHONE, sent.phoneNumber());
        assertEquals(MESSAGE, sent.message());
        assertEquals("Transactional", sent.messageAttributes().get("AWS.SNS.SMS.SMSType").stringValue());
    }

    @Test
    void sendShouldThrowSmsDeliveryExceptionWhenSnsReturnsError() {
        when(snsClient.publish(any(PublishRequest.class)))
                .thenThrow(SnsException.builder().message("SNS error").build());

        SmsDeliveryException ex = assertThrows(SmsDeliveryException.class,
                () -> snsSmsSenderAdapter.send(PHONE, MESSAGE));

        assertEquals(SMS_DELIVERY_FAILED_MESSAGE, ex.getMessage());
    }

    @Test
    void sendShouldThrowSmsDeliveryExceptionWhenSdkClientFails() {
        when(snsClient.publish(any(PublishRequest.class)))
                .thenThrow(SdkClientException.create("Connection refused"));

        SmsDeliveryException ex = assertThrows(SmsDeliveryException.class,
                () -> snsSmsSenderAdapter.send(PHONE, MESSAGE));

        assertEquals(SMS_DELIVERY_FAILED_MESSAGE, ex.getMessage());
    }
}
