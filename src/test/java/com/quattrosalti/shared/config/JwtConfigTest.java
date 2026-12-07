package com.quattrosalti.shared.config;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

import com.quattrosalti.shared.security.UserRole;

import static org.assertj.core.api.Assertions.assertThat;

class JwtConfigTest {

        private final JwtAuthenticationConverter converter = new JwtConfig().jwtAuthenticationConverter();

        @ParameterizedTest
        @EnumSource(UserRole.class)
        void shouldMapRoleClaimToRoleAuthority(UserRole role) {
                assertThat(roleAuthorities(jwtWithRole(role.name())))
                                .containsExactly("ROLE_" + role.name());
        }

        @Test
        void shouldGiveNoRoleAuthoritiesWhenRoleClaimIsMissing() {
                Jwt jwt = Jwt.withTokenValue("token")
                                .header("alg", "HS256")
                                .subject(UUID.randomUUID().toString())
                                .build();

                assertThat(roleAuthorities(jwt)).isEmpty();
        }

        private List<String> roleAuthorities(Jwt jwt) {
                return converter.convert(jwt).getAuthorities().stream()
                                .map(authority -> authority.getAuthority())
                                .filter(Objects::nonNull)
                                .filter(authority -> authority.startsWith("ROLE_"))
                                .toList();
        }

        private static Jwt jwtWithRole(String role) {
                return Jwt.withTokenValue("token")
                                .header("alg", "HS256")
                                .subject(UUID.randomUUID().toString())
                                .claim("role", role)
                                .build();
        }
}