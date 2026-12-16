package com.quattrosalti.auth.domain.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.quattrosalti.auth.domain.entity.User;
import com.quattrosalti.auth.domain.repository.UserRepository;
import com.quattrosalti.shared.security.UserRole;

import jakarta.transaction.Transactional;

@Service
public class UserService {

    private static final Logger log = LoggerFactory
            .getLogger(UserService.class);
    private static final int MIN_PASSWORD_LENGTH = 12;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void createInitialManagerIfNoUsers(
            String username,
            String password) {

        if (userRepository.count() > 0)
            return;

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "No users exist: set FIRST_MANAGER_USERNAME and FIRST_MANAGER_PASSWORD to create the initial manager");
        }

        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalStateException(
                    "FIRST_MANAGER_PASSWORD must be at least " + MIN_PASSWORD_LENGTH + " characters long");
        }

        User manager = new User(
                username,
                passwordEncoder.encode(password),
                UserRole.MANAGER);

        userRepository.save(manager);

        log.info(
                "Created initial manager '{}'; password change required at first login",
                manager.getUsername());
    }

}
