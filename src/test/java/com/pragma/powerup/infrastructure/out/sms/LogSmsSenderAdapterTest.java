package com.pragma.powerup.infrastructure.out.sms;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class LogSmsSenderAdapterTest {

    private final LogSmsSenderAdapter logSmsSenderAdapter = new LogSmsSenderAdapter();

    @Test
    void sendShouldLogMessageWithoutThrowing() {
        assertDoesNotThrow(() -> logSmsSenderAdapter.send(
                "+573001234567",
                "Your order is ready. Your pickup PIN is: 123456"));
    }
}
