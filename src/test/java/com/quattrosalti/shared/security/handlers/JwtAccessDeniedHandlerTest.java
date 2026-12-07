package com.quattrosalti.shared.security.handlers;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import tools.jackson.core.type.TypeReference;

import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.json.JsonMapper;

public class JwtAccessDeniedHandlerTest {
    private final JsonMapper objectMapper = JsonMapper.builder().build();
    private final JwtAccessDeniedHandler accessDeniedHandler = new JwtAccessDeniedHandler(
            objectMapper);

    @Test
    void shouldRespondForbiddenWithApiResponseBody() throws Exception {
        var request = new MockHttpServletRequest();
        var response = new MockHttpServletResponse();

        accessDeniedHandler.handle(
                request,
                response,
                new AccessDeniedException("test"));

        assertThat(response.getStatus()).isEqualTo(HttpServletResponse.SC_FORBIDDEN);
        assertThat(response.getContentType()).isEqualTo(MediaType.APPLICATION_JSON_VALUE);

        Map<String, Object> body = objectMapper.readValue(
                response.getContentAsString(),
                new TypeReference<Map<String, Object>>() {
                });

        assertThat(body)
                .containsEntry("success", false)
                .containsEntry("message", "Access denied")
                .containsKey("timestamp")
                .doesNotContainKey("data");
    }

}
