package com.pragma.powerup.infrastructure.out.sms;

import com.pragma.powerup.domain.spi.ISmsSenderPort;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LogSmsSenderAdapter implements ISmsSenderPort {

    @Override
    public void send(String phone, String message) {
        log.info("SMS sent via log provider to {}: {}", phone, message);
    }
}
