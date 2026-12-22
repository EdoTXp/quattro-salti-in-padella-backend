package com.quattrosalti.testsupport;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

import com.quattrosalti.shared.config.JwtConfig;
import com.quattrosalti.shared.config.JwtProperties;
import com.quattrosalti.shared.config.SecurityConfig;
import com.quattrosalti.shared.security.handlers.JwtAccessDeniedHandler;
import com.quattrosalti.shared.security.handlers.JwtAuthenticationEntryPoint;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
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
        "app.jwt.refresh-token-ttl=7d"
})
public @interface WebSecurityTest {

}
