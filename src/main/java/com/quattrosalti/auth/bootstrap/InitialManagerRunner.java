package com.quattrosalti.auth.bootstrap;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.quattrosalti.auth.domain.service.UserService;

@Component
public class InitialManagerRunner implements ApplicationRunner {

    private final UserService userService;
    private final InitialManagerProperties properties;

    public InitialManagerRunner(
            UserService userService,
            InitialManagerProperties properties) {

        this.userService = userService;
        this.properties = properties;
    }

    @Override
    public void run(ApplicationArguments args) {
        userService.createInitialManagerIfNoUsers(
                properties.username(),
                properties.password());
    }
}