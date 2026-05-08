package com.hellcat.tpo3.selenium;

import java.util.Objects;

/**
 * Учётные данные из {@code -Dgoogle.email} / {@code -Dgoogle.password}
 * или переменных окружения {@code GOOGLE_EMAIL} / {@code GOOGLE_PASSWORD}.
 */
public final class Credentials {

    private Credentials() {
    }

    public static boolean isConfigured() {
        return email() != null && password() != null;
    }

    public static String email() {
        return firstNonBlank(
                System.getProperty("google.email"),
                System.getProperty("googleEmail"),
                System.getenv("GOOGLE_EMAIL")
        );
    }

    public static String password() {
        return firstNonBlank(
                System.getProperty("google.password"),
                System.getProperty("googlePassword"),
                System.getenv("GOOGLE_PASSWORD")
        );
    }

    /** URL публичной группы для сценариев GRP-01 / GRP-02 (присоединиться / выйти). */
    public static String publicGroupUrl() {
        return firstNonBlank(
                System.getProperty("test.public.group.url"),
                System.getProperty("testPublicGroupUrl"),
                System.getenv("TEST_PUBLIC_GROUP_URL")
        );
    }

    private static String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                return v.trim();
            }
        }
        return null;
    }

    public static void requireAccount() {
        Objects.requireNonNull(email(), "Задайте google.email или GOOGLE_EMAIL");
        Objects.requireNonNull(password(), "Задайте google.password или GOOGLE_PASSWORD");
    }
}
