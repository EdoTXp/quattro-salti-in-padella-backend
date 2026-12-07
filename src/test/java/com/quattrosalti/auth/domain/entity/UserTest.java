package com.quattrosalti.auth.domain.entity;

import org.junit.jupiter.api.Test;

import com.quattrosalti.shared.security.UserRole;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class UserTest {

    private static final String PASSWORD_HASH = "hashed-password";

    @Test
    void shouldNormalizeUsernameWhenCreatingUser() {
        User user = new User(
                "  MARCO ",
                PASSWORD_HASH,
                UserRole.COOK);

        assertThat(user.getUsername()).isEqualTo("marco");
    }

    @Test
    void shouldStartWithMustChangePasswordAndActiveWhenCreated() {
        User user = new User(
                "marco",
                PASSWORD_HASH,
                UserRole.COOK);

        assertThat(user.isMustChangePassword()).isTrue();
        assertThat(user.isActive()).isTrue();
    }

    @Test
    void shouldFailWhenPasswordHashIsNull() {
        assertThatThrownBy(() -> new User(
                "marco",
                null,
                UserRole.COOK))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldFailWhenUsernameIsBlank() {
        assertThatThrownBy(() -> new User(
                "   ",
                PASSWORD_HASH,
                UserRole.COOK))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldFailWhenUsernameIsNull() {
        assertThatThrownBy(() -> new User(
                null,
                PASSWORD_HASH,
                UserRole.COOK))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldFailWhenRoleIsNull() {
        assertThatThrownBy(() -> new User(
                "marco",
                PASSWORD_HASH,
                null))
                .isInstanceOf(NullPointerException.class);
    }

}
