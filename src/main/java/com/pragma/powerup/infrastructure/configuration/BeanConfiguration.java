package com.pragma.powerup.infrastructure.configuration;

import com.pragma.powerup.domain.api.ISmsServicePort;
import com.pragma.powerup.domain.spi.ISmsSenderPort;
import com.pragma.powerup.domain.usecase.SmsUseCase;
import com.pragma.powerup.domain.validation.SmsValidator;
import com.pragma.powerup.infrastructure.out.sms.LogSmsSenderAdapter;
import com.pragma.powerup.infrastructure.out.sms.SnsSmsSenderAdapter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.EnvironmentVariableCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sns.SnsClient;

@Configuration
public class BeanConfiguration {

    @Bean
    @ConditionalOnProperty(name = "sms.provider", havingValue = "log", matchIfMissing = true)
    public ISmsSenderPort logSmsSenderPort() {
        return new LogSmsSenderAdapter();
    }

    @Bean
    @ConditionalOnProperty(name = "sms.provider", havingValue = "sns")
    public SnsClient snsClient(@Value("${aws.region}") String region) {
        return SnsClient.builder()
                .region(Region.of(region))
                .credentialsProvider(EnvironmentVariableCredentialsProvider.create())
                .build();
    }

    @Bean
    @ConditionalOnProperty(name = "sms.provider", havingValue = "sns")
    public ISmsSenderPort snsSmsSenderPort(SnsClient snsClient) {
        return new SnsSmsSenderAdapter(snsClient);
    }

    @Bean
    public SmsValidator smsValidator() {
        return new SmsValidator();
    }

    @Bean
    public ISmsServicePort smsServicePort(ISmsSenderPort smsSenderPort, SmsValidator smsValidator) {
        return new SmsUseCase(smsSenderPort, smsValidator);
    }

}