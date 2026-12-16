package com.quattrosalti.auth.domain.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.quattrosalti.auth.domain.entity.User;
import com.quattrosalti.auth.domain.repository.UserRepository;
import com.quattrosalti.shared.security.UserRole;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    private static final String VALID_USERNAME = "admin";
    private static final String VALID_PASSWORD = "a-long-enough-password";

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(
                userRepository,
                passwordEncoder);
    }

    @Test
    void shouldCreateManagerWhenNoUsersExist() {
        when(userRepository.count()).thenReturn(0L);
        when(passwordEncoder.encode(VALID_PASSWORD)).thenReturn("encoded-hash");

        userService.createInitialManagerIfNoUsers(
                VALID_USERNAME,
                VALID_PASSWORD);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());

        User saved = captor.getValue();
        assertThat(saved.getUsername()).isEqualTo(VALID_USERNAME);
        assertThat(saved.getRole()).isEqualTo(UserRole.MANAGER);
        assertThat(saved.getPasswordHash()).isEqualTo("encoded-hash");
        assertThat(saved.isMustChangePassword()).isTrue();
    }

    @Test
    void shouldDoNothingWhenUsersExist() {
        when(userRepository.count()).thenReturn(1L);

        userService.createInitialManagerIfNoUsers(
                VALID_USERNAME,
                VALID_PASSWORD);

        verify(userRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void shouldFailWhenUsernameIsMissing(String username) {
        when(userRepository.count()).thenReturn(0L);

        assertThatThrownBy(() -> userService.createInitialManagerIfNoUsers(
                username,
                VALID_PASSWORD))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("FIRST_MANAGER_USERNAME");

        verify(userRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "   ", "            " })
    void shouldFailWhenPasswordIsMissing(String password) {
        when(userRepository.count()).thenReturn(0L);

        assertThatThrownBy(() -> userService.createInitialManagerIfNoUsers(
                VALID_USERNAME,
                password))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("FIRST_MANAGER_USERNAME and FIRST_MANAGER_PASSWORD");

        verify(userRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }

    @ParameterizedTest
    @ValueSource(strings = { "short", "12345678901" })
    void shouldFailWhenPasswordIsTooShort(String password) {
        when(userRepository.count()).thenReturn(0L);

        assertThatThrownBy(() -> userService.createInitialManagerIfNoUsers(
                VALID_USERNAME,
                password))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("at least 12 characters");

        verify(userRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void shouldAcceptPasswordWithExactlyMinimumLength() {
        when(userRepository.count()).thenReturn(0L);
        when(passwordEncoder.encode("123456789012")).thenReturn("encoded-hash");

        userService.createInitialManagerIfNoUsers(VALID_USERNAME, "123456789012");

        verify(userRepository).save(any(User.class));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void shouldDoNothingWhenUsersExistEvenIfCredentialsAreMissing(String missing) {
        when(userRepository.count()).thenReturn(1L);

        assertThatCode(() -> userService.createInitialManagerIfNoUsers(missing, missing))
                .doesNotThrowAnyException();

        verify(userRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }
}
