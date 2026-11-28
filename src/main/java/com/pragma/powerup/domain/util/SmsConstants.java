package com.pragma.powerup.domain.util;

public class SmsConstants {

    private SmsConstants() {
        /* This utility class should not be instantiated */
    }
    public static final String SMS_DATA_REQUIRED_MESSAGE = "SMS data is required";

    public static final String PHONE_REQUIRED_MESSAGE = "You must provide a phone number";

    public static final String PHONE_REGEX = "^\\+?\\d{10,12}$";

    public static final String PHONE_INVALID_MESSAGE =
            "Phone must have between 10 and 12 digits and may start with +";

    public static final String MESSAGE_REQUIRED_MESSAGE = "You must provide a message";

    public static final String SMS_DELIVERY_FAILED_MESSAGE =
            "The SMS could not be sent, please try again later";
}
