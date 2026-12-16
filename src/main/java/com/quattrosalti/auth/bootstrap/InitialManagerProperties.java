package com.quattrosalti.auth.bootstrap;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.bootstrap.manager")
public record InitialManagerProperties(String username, String password) {

}
