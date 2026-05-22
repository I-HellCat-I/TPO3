package com.hellcat.tpo3.selenium;

import io.github.cdimascio.dotenv.Dotenv;

import java.util.Objects;

/**
 * Учётные данные из {@code -Dgoogle.email} / {@code -Dgoogle.password}
 * или переменных окружения {@code GOOGLE_EMAIL} / {@code GOOGLE_PASSWORD}.
 */

public class Credentials {
    private static final String email;
    private static final String password;
    private static final String publicGroupUrl;

    static {
        Dotenv dotenv = Dotenv.load();

        email = dotenv.get("GOOGLE_EMAIL");
        password = dotenv.get("GOOGLE_PASSWORD");
        publicGroupUrl = dotenv.get("TEST_PUBLIC_GROUP_URL");
    }

    public static String getEmail() {
        return email;
    }

    public static String getPassword() {
        return password;
    }
    public static String getPublicGroupUrl() {
        return publicGroupUrl;
    }

    public static boolean isConfigured() {
        return getEmail() != null && getPassword() != null;
    }

    public static void requireAccount() {
        Objects.requireNonNull(getEmail(), "Задайте google.email или GOOGLE_EMAIL");
        Objects.requireNonNull(getPassword(), "Задайте google.password или GOOGLE_PASSWORD");
    }
}
