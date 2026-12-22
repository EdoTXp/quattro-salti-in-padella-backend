package com.quattrosalti.shared.exception;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.quattrosalti.testsupport.WebSecurityTest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

@WebMvcTest(ExceptionProbeController.class)
@WebSecurityTest
public class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturn401WhenCredentialsAreInvalid() throws Exception {
        mockMvc.perform(get("/probe/errors/invalid-credentials").with(jwt()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value(ApiErrorMessages.INVALID_CREDENTIALS))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    void shouldReturn500WithoutLeakingDetailsWhenUnexpectedExceptionOccurs() throws Exception {
        mockMvc.perform(get("/probe/errors/boom").with(jwt()))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value(ApiErrorMessages.INTERNAL_SERVER_ERROR))
                .andExpect(content().string(not(containsString("secret-detail"))));
    }

    @Test
    void shouldReturn400WithFieldErrorsWhenValidationFails() throws Exception {
        mockMvc.perform(post("/probe/errors/validate")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value(ApiErrorMessages.VALIDATION_FAILED))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.errors[0].field").value("name"));
    }

    @Test
    void shouldReturn400WhenJsonIsMalformed() throws Exception {
        mockMvc.perform(post("/probe/errors/validate")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(ApiErrorMessages.REQUEST_FAILED));
    }

    @Test
    void shouldReturn405WhenMethodIsNotAllowed() throws Exception {
        mockMvc.perform(get("/probe/errors/validate").with(jwt()))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value(ApiErrorMessages.REQUEST_FAILED));

    }

    @Test
    void shouldReturn404WhenPathDoesNotExist() throws Exception {
        mockMvc.perform(get("/probe/errors/does-not-exist").with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value(ApiErrorMessages.REQUEST_FAILED));
    }
}
