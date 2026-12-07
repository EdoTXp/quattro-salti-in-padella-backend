package com.quattrosalti.shared.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.quattrosalti.shared.config.JwtConfig;
import com.quattrosalti.shared.config.JwtProperties;
import com.quattrosalti.shared.config.SecurityConfig;
import com.quattrosalti.shared.security.handlers.JwtAccessDeniedHandler;
import com.quattrosalti.shared.security.handlers.JwtAuthenticationEntryPoint;

@WebMvcTest(SecurityProbeController.class)
@Import({
                SecurityConfig.class,
                JwtConfig.class,
                JwtAuthenticationEntryPoint.class,
                JwtAccessDeniedHandler.class
})
@EnableConfigurationProperties(JwtProperties.class)
@TestPropertySource(properties = {
                "app.jwt.secret=test-secret-test-secret-test-secret-123",
                "app.jwt.access-token-ttl=15m",
                "app.jwt.refresh-token-ttl=7d" })
public class SecurityWiringTest {

        private final MockMvc mockMvc;

        @Autowired
        public SecurityWiringTest(MockMvc mockMvc) {
                this.mockMvc = mockMvc;
        }

        @ParameterizedTest
        @ValueSource(strings = {
                        "/probe/manager",
                        "/probe/chef",
                        "/probe/cook",
                        "/probe/waiter" })
        void shouldReturn401WhenNoToken(String path) throws Exception {
                mockMvc.perform(get(path))
                                .andExpect(status().isUnauthorized())
                                .andExpect(jsonPath("$.success")
                                                .value(false));
        }

        @Test
        void shouldReturn401WhenTokenIsInvalid() throws Exception {
                mockMvc.perform(get("/probe/cook")
                                .header(
                                                "Authorization",
                                                "Bearer abc"))
                                .andExpect(status().isUnauthorized())
                                .andExpect(jsonPath("$.message")
                                                .value("Authentication required"));
        }

        @Test
        void shouldReturnApiResponseBodyWhenForbidden() throws Exception {
                mockMvc.perform(get("/probe/manager").with(jwt().authorities(
                                new SimpleGrantedAuthority("ROLE_WAITER"))))
                                .andExpect(status().isForbidden())
                                .andExpect(jsonPath("$.success")
                                                .value(false))
                                .andExpect(jsonPath("$.message")
                                                .value("Access denied"));
        }

        @ParameterizedTest
        @CsvSource({
                        "/probe/manager,MANAGER,200",
                        "/probe/manager,CHEF,403",
                        "/probe/manager,COOK,403",
                        "/probe/manager,WAITER,403",
                        "/probe/chef,MANAGER,200",
                        "/probe/chef,CHEF,200",
                        "/probe/chef,COOK,403",
                        "/probe/chef,WAITER,403",
                        "/probe/cook,MANAGER,200",
                        "/probe/cook,CHEF,200",
                        "/probe/cook,COOK,200",
                        "/probe/cook,WAITER,403",
                        "/probe/waiter,MANAGER,200",
                        "/probe/waiter,CHEF,403",
                        "/probe/waiter,COOK,403",
                        "/probe/waiter,WAITER,200"
        })
        void shouldRespectRoleHierarchy(String path, UserRole role, int expectedStatus) throws Exception {
                mockMvc.perform(get(path).with(jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_" + role.name()))))
                                .andExpect(status().is(expectedStatus));
        }

}
