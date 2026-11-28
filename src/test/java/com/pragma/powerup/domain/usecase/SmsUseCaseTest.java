package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.exception.InvalidSmsDataException;
import com.pragma.powerup.domain.model.SmsModel;
import com.pragma.powerup.domain.spi.ISmsSenderPort;
import com.pragma.powerup.domain.validation.SmsValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.pragma.powerup.domain.util.SmsConstants.PHONE_REQUIRED_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class SmsUseCaseTest {

    private static final String PHONE = "+573001234567";
    private static final String MESSAGE = "Your order is ready. Your pickup PIN is: 123456";

    @Mock
    private ISmsSenderPort smsSenderPort;

    @Mock
    private SmsValidator smsValidator;

    @InjectMocks
    private SmsUseCase smsUseCase;

    @Test
    void sendShouldValidateAndDelegateToSenderWhenDataIsValid() {
        SmsModel sms = new SmsModel(PHONE, MESSAGE);

        smsUseCase.send(sms);

        verify(smsValidator).validate(sms);
        verify(smsSenderPort).send(PHONE, MESSAGE);
    }

    @Test
    void sendShouldThrowAndNotCallSenderWhenValidationFails() {
        SmsModel sms = new SmsModel(null, MESSAGE);
        doThrow(new InvalidSmsDataException(PHONE_REQUIRED_MESSAGE))
                .when(smsValidator).validate(sms);

        InvalidSmsDataException ex = assertThrows(InvalidSmsDataException.class,
                () -> smsUseCase.send(sms));

        assertEquals(PHONE_REQUIRED_MESSAGE, ex.getMessage());
        verifyNoInteractions(smsSenderPort);
    }
}
