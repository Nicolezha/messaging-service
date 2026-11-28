package com.pragma.powerup.domain.validation;

import com.pragma.powerup.domain.exception.InvalidSmsDataException;
import com.pragma.powerup.domain.model.SmsModel;

import java.util.regex.Pattern;

import static com.pragma.powerup.domain.util.SmsConstants.*;

public class SmsValidator {

    private static final Pattern PHONE_PATTERN = Pattern.compile(PHONE_REGEX);

    public void validate(SmsModel smsModel) {
        if (smsModel == null) {
            throw new InvalidSmsDataException(SMS_DATA_REQUIRED_MESSAGE);
        }
        validatePhone(smsModel.getPhone());
        validateMessage(smsModel.getMessage());
    }

    private void validatePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new InvalidSmsDataException(PHONE_REQUIRED_MESSAGE);
        }
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            throw new InvalidSmsDataException(PHONE_INVALID_MESSAGE);
        }
    }

    private void validateMessage(String message) {
        if (message == null || message.isBlank()) {
            throw new InvalidSmsDataException(MESSAGE_REQUIRED_MESSAGE);
        }
    }
}
