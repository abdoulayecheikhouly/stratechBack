package com.stratech.site.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;

@ConfigurationProperties("stratech")
public record StratechProperties(Admin admin, Media media, Mail mail) {

    public record Admin(String email, String password, String fullName) {
    }

    public record Media(Path directory) {
    }

    public record Mail(String from) {
    }
}
