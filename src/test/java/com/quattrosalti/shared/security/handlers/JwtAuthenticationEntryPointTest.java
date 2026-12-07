package com.quattrosalti.shared.security.handlers;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.InsufficientAuthenticationException;

import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

public class JwtAuthenticationEntryPointTest {
    private final JsonMapper objectMapper = JsonMapper.builder().build();
    private final JwtAuthenticationEntryPoint entryPoint = new JwtAuthenticationEntryPoint(
            objectMapper);

    @Test
    void shouldRespondUnauthorizedWithApiResponseBody() throws Exception {
        var request = new MockHttpServletRequest();
        var response = new MockHttpServletResponse();

        entryPoint.commence(
                request,
                response,
                new InsufficientAuthenticationException("test"));

        assertThat(response.getStatus()).isEqualTo(HttpServletResponse.SC_UNAUTHORIZED);
        assertThat(response.getContentType()).isEqualTo(MediaType.APPLICATION_JSON_VALUE);

        Map<String, Object> body = objectMapper.readValue(
                response.getContentAsString(),
                new TypeReference<Map<String, Object>>() {
                });

        assertThat(body)
                .containsEntry("success", false)
                .containsEntry("message", "Authentication required")
                .containsKey("timestamp")
                .doesNotContainKey("data");
    }
}
