package com.quattrosalti.shared.config;

import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public class SecurityConfigTest {

    private final RoleHierarchy hierarchy = SecurityConfig.roleHierarchy();

    @ParameterizedTest
    @CsvSource({
            "MANAGER,CHEF",
            "MANAGER,WAITER",
            "MANAGER,COOK",
            "CHEF,COOK" })
    void shouldReachLowerRole(String from, String to) {

        assertThat(reachable(from)).contains("ROLE_" + to);
    }

    @ParameterizedTest
    @CsvSource({ "WAITER,COOK", "WAITER,CHEF", "CHEF,WAITER", "COOK,WAITER", "COOK,CHEF" })
    void shouldNotReachUnrelatedRole(String from, String to) {
        assertThat(reachable(from)).doesNotContain("ROLE_" + to);
    }

    private List<String> reachable(String role) {
        return hierarchy.getReachableGrantedAuthorities(
                List.of(new SimpleGrantedAuthority("ROLE_" + role)))
                .stream()
                .map(a -> a.getAuthority())
                .filter(Objects::nonNull)
                .toList();
    }

}
