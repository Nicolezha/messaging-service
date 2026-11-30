package com.pragma.powerup.domain.validation;

import com.pragma.powerup.domain.exception.InvalidSmsDataException;
import com.pragma.powerup.domain.model.SmsModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static com.pragma.powerup.domain.util.SmsConstants.MESSAGE_REQUIRED_MESSAGE;
import static com.pragma.powerup.domain.util.SmsConstants.PHONE_INVALID_MESSAGE;
import static com.pragma.powerup.domain.util.SmsConstants.PHONE_REQUIRED_MESSAGE;
import static com.pragma.powerup.domain.util.SmsConstants.SMS_DATA_REQUIRED_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SmsValidatorTest {

    private static final String VALID_PHONE = "+573001234567";
    private static final String VALID_MESSAGE = "Your order is ready. Your pickup PIN is: 123456";

    private final SmsValidator smsValidator = new SmsValidator();

    @ParameterizedTest
    @ValueSource(strings = {"+573001234567", "3001234567", "573001234567"})
    void validateShouldPassWhenPhoneAndMessageAreValid(String phone) {
        SmsModel sms = new SmsModel();
        sms.setPhone(phone);
        sms.setMessage(VALID_MESSAGE);

        assertDoesNotThrow(() -> smsValidator.validate(sms));
    }

    @Test
    void validateShouldThrowWhenSmsModelIsNull() {
        InvalidSmsDataException ex = assertThrows(InvalidSmsDataException.class,
                () -> smsValidator.validate(null));

        assertEquals(SMS_DATA_REQUIRED_MESSAGE, ex.getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void validateShouldThrowWhenPhoneIsMissing(String phone) {
        SmsModel sms = new SmsModel(phone, VALID_MESSAGE);

        InvalidSmsDataException ex = assertThrows(InvalidSmsDataException.class,
                () -> smsValidator.validate(sms));

        assertEquals(PHONE_REQUIRED_MESSAGE, ex.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345", "+5730012345678", "abc3001234567", "+57-300-1234567"})
    void validateShouldThrowWhenPhoneFormatIsInvalid(String phone) {
        SmsModel sms = new SmsModel(phone, VALID_MESSAGE);

        InvalidSmsDataException ex = assertThrows(InvalidSmsDataException.class,
                () -> smsValidator.validate(sms));

        assertEquals(PHONE_INVALID_MESSAGE, ex.getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void validateShouldThrowWhenMessageIsMissing(String message) {
        SmsModel sms = new SmsModel(VALID_PHONE, message);

        InvalidSmsDataException ex = assertThrows(InvalidSmsDataException.class,
                () -> smsValidator.validate(sms));

        assertEquals(MESSAGE_REQUIRED_MESSAGE, ex.getMessage());
    }
}
