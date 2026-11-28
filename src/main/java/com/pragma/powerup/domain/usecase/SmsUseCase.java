package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.api.ISmsServicePort;
import com.pragma.powerup.domain.model.SmsModel;
import com.pragma.powerup.domain.spi.ISmsSenderPort;
import com.pragma.powerup.domain.validation.SmsValidator;

public class SmsUseCase implements ISmsServicePort {

    private final ISmsSenderPort smsSenderPort;
    private final SmsValidator smsValidator;

    public SmsUseCase(ISmsSenderPort smsSenderPort, SmsValidator smsValidator) {
        this.smsSenderPort = smsSenderPort;
        this.smsValidator = smsValidator;
    }

    @Override
    public void send(SmsModel smsModel) {
        smsValidator.validate(smsModel);
        smsSenderPort.send(smsModel.getPhone(), smsModel.getMessage());
    }
}
