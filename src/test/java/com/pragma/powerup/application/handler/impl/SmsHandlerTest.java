package com.pragma.powerup.application.handler.impl;

import com.pragma.powerup.application.dto.request.SmsRequestDto;
import com.pragma.powerup.application.mapper.ISmsRequestMapper;
import com.pragma.powerup.domain.api.ISmsServicePort;
import com.pragma.powerup.domain.model.SmsModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SmsHandlerTest {

    @Mock
    private ISmsServicePort smsServicePort;

    @Mock
    private ISmsRequestMapper smsRequestMapper;

    @InjectMocks
    private SmsHandler smsHandler;

    @Test
    void sendShouldMapRequestAndDelegateToServicePort() {
        SmsRequestDto request = new SmsRequestDto();
        request.setPhone("+573001234567");
        request.setMessage("Your order is ready. Your pickup PIN is: 123456");
        SmsModel model = new SmsModel(request.getPhone(), request.getMessage());

        when(smsRequestMapper.toSms(request)).thenReturn(model);

        smsHandler.send(request);

        verify(smsServicePort).send(model);
    }
}
