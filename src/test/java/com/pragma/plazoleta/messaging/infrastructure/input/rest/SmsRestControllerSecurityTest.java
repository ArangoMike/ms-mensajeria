package com.pragma.plazoleta.messaging.infrastructure.input.rest;

import com.pragma.plazoleta.messaging.application.dto.request.SmsRequestDto;
import com.pragma.plazoleta.messaging.application.handler.ISmsHandler;
import com.pragma.plazoleta.messaging.infrastructure.configuration.SecurityConfiguration;
import com.pragma.plazoleta.messaging.infrastructure.exception.SmsDeliveryException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SmsRestController.class)
@Import(SecurityConfiguration.class)
class SmsRestControllerSecurityTest {

    private static final String SMS_URL = "/api/v1/sms";
    private static final String VALID_SMS_JSON = """
            { "phoneNumber": "+573005698325", "message": "Tu pedido está listo. Tu pin es 482913" }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ISmsHandler smsHandler;

    @Test
    void sendSms_withoutToken_returns401() throws Exception {
        mockMvc.perform(post(SMS_URL).contentType(MediaType.APPLICATION_JSON).content(VALID_SMS_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sendSms_withCustomerRole_returns403() throws Exception {
        mockMvc.perform(post(SMS_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_SMS_JSON))
                .andExpect(status().isForbidden());
        verify(smsHandler, never()).sendSms(any());
    }

    @Test
    void sendSms_withEmployeeRole_returns204() throws Exception {
        mockMvc.perform(post(SMS_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_EMPLOYEE")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_SMS_JSON))
                .andExpect(status().isNoContent());
        verify(smsHandler).sendSms(new SmsRequestDto("+573005698325", "Tu pedido está listo. Tu pin es 482913"));
    }

    @Test
    void sendSms_withInvalidPhone_returns400() throws Exception {
        mockMvc.perform(post(SMS_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_EMPLOYEE")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "phoneNumber": "+5730056983251234", "message": "Hola" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.phoneNumber").exists());
    }

    @Test
    void sendSms_withBlankMessage_returns400() throws Exception {
        mockMvc.perform(post(SMS_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_EMPLOYEE")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "phoneNumber": "+573005698325", "message": "" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void sendSms_whenProviderFails_returns503() throws Exception {
        doThrow(new SmsDeliveryException(new RuntimeException("down"))).when(smsHandler).sendSms(any());

        mockMvc.perform(post(SMS_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_EMPLOYEE")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_SMS_JSON))
                .andExpect(status().isServiceUnavailable());
    }
}
