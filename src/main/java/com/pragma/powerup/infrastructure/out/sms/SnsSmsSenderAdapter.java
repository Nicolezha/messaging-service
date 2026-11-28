package com.pragma.powerup.infrastructure.out.sms;

import com.pragma.powerup.domain.exception.SmsDeliveryException;
import com.pragma.powerup.domain.spi.ISmsSenderPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.MessageAttributeValue;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.PublishResponse;

import java.util.Map;

import static com.pragma.powerup.domain.util.SmsConstants.SMS_DELIVERY_FAILED_MESSAGE;

@Slf4j
@RequiredArgsConstructor
public class SnsSmsSenderAdapter implements ISmsSenderPort {

    private final SnsClient snsClient;

    @Override
    public void send(String phone, String message) {
        Map<String, MessageAttributeValue> attributes = Map.of(
                "AWS.SNS.SMS.SMSType",
                MessageAttributeValue.builder()
                        .dataType("String")
                        .stringValue("Transactional")
                        .build()
        );

        PublishRequest request = PublishRequest.builder()
                .phoneNumber(phone)
                .message(message)
                .messageAttributes(attributes)
                .build();

        try {
            PublishResponse response = snsClient.publish(request);
            log.info("SMS sent via SNS to {}, messageId={}", phone, response.messageId());
        } catch (SdkException e) {
            log.error("Failed to send SMS via SNS to {}: {}", phone, e.getMessage());
            throw new SmsDeliveryException(SMS_DELIVERY_FAILED_MESSAGE);
        }
    }
}
