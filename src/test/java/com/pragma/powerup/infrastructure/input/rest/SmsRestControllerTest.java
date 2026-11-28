package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.request.SmsRequestDto;
import com.pragma.powerup.application.handler.ISmsHandler;
import com.pragma.powerup.domain.exception.InvalidSmsDataException;
import com.pragma.powerup.domain.exception.SmsDeliveryException;
import com.pragma.powerup.infrastructure.exceptionhandler.ControllerAdvisor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static com.pragma.powerup.domain.util.SmsConstants.PHONE_INVALID_MESSAGE;
import static com.pragma.powerup.domain.util.SmsConstants.SMS_DELIVERY_FAILED_MESSAGE;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class SmsRestControllerTest {

    private static final String URL = "/api/v1/sms";

    private static final String VALID_BODY = """
            {
              "phone": "+573001234567",
              "message": "Your order is ready. Your pickup PIN is: 123456"
            }
            """;

    @Mock
    private ISmsHandler smsHandler;

    @InjectMocks
    private SmsRestController smsRestController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(smsRestController)
                .setControllerAdvice(new ControllerAdvisor())
                .build();
    }

    @Test
    void sendShouldReturn200AndDelegateToHandlerWhenRequestIsValid() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isOk());

        ArgumentCaptor<SmsRequestDto> captor = ArgumentCaptor.forClass(SmsRequestDto.class);
        verify(smsHandler).send(captor.capture());
        assertEquals("+573001234567", captor.getValue().getPhone());
        assertEquals("Your order is ready. Your pickup PIN is: 123456", captor.getValue().getMessage());
    }

    @Test
    void sendShouldReturn400WhenPhoneIsBlank() throws Exception {
        String body = """
                {
                  "phone": "",
                  "message": "Your order is ready"
                }
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("phone")));

        verifyNoInteractions(smsHandler);
    }

    @Test
    void sendShouldReturn400WhenMessageIsBlank() throws Exception {
        String body = """
                {
                  "phone": "+573001234567",
                  "message": "   "
                }
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("message")));

        verifyNoInteractions(smsHandler);
    }

    @Test
    void sendShouldReturn400WhenDomainValidationFails() throws Exception {
        doThrow(new InvalidSmsDataException(PHONE_INVALID_MESSAGE))
                .when(smsHandler).send(any(SmsRequestDto.class));

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(PHONE_INVALID_MESSAGE));
    }

    @Test
    void sendShouldReturn503WhenSmsDeliveryFails() throws Exception {
        doThrow(new SmsDeliveryException(SMS_DELIVERY_FAILED_MESSAGE))
                .when(smsHandler).send(any(SmsRequestDto.class));

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value(SMS_DELIVERY_FAILED_MESSAGE));
    }
}
