package com.example.framework.web.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.UUID;

public class ConfigReader {
    private static final Properties PROPERTIES = new Properties();
    private static final String SIGN_UP_EMAIL;

    static {
        try (InputStream input = ConfigReader.class
                .getClassLoader()
                .getResourceAsStream("config.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                        "config.properties was not found in test resources"
                );
            }

            PROPERTIES.load(input);

        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }

        SIGN_UP_EMAIL = resolveSignUpEmail();
    }

    private ConfigReader() {
    }

    public static String getRequiredProperty(String key) {
        String value = PROPERTIES.getProperty(key);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Required property is missing: " + key
            );
        }

        return value.trim();
    }

    public static String getBrowser() {
        String override = System.getProperty("browser");

        if (override != null && !override.isBlank()) {
            return override.trim().toLowerCase();
        }

        return getRequiredProperty("browser").toLowerCase();
    }

    public static String getBaseUrl() {
        return getRequiredProperty("base.url");
    }

    public static String getSignUpName() {
        return getRequiredProperty("signup.name");
    }

    public static String getSignUpEmail() {
        return SIGN_UP_EMAIL;
    }

    private static String resolveSignUpEmail() {
        String configured = PROPERTIES.getProperty("signup.email");

        if (configured != null && !configured.isBlank()) {
            return configured.trim();
        }

        return "user_" + UUID.randomUUID().toString().replace("-", "") + "@test.com";
    }

    public static String getTitle() {
        return getRequiredProperty("title");
    }

    public static String getLoginEmail() {
        return getRequiredProperty("login.email");
    }

    public static String getPassword() {
        return getRequiredProperty("password");
    }

    public static String getDay() {
        return getRequiredProperty("dob");
    }

    public static String getMonth() {
        return getRequiredProperty("mob");
    }

    public static String getYear() {
        return getRequiredProperty("yob");
    }

    public static String getLastName() {
        return getRequiredProperty("last.name");
    }

    public static String getAddress() {
        return getRequiredProperty("address");
    }

    public static String getCountry() {
        return getRequiredProperty("country");
    }

    public static String getState() {
        return getRequiredProperty("state");
    }

    public static String getCity() {
        return getRequiredProperty("city");
    }

    public static String getZipCode() {
        return getRequiredProperty("zipcode");
    }

    public static String getMobileNumber() {
        return getRequiredProperty("mobile.number");
    }
}
