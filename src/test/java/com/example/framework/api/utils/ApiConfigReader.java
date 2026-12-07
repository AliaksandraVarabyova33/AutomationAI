package com.example.framework.api.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ApiConfigReader {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = ApiConfigReader.class
                .getClassLoader()
                .getResourceAsStream("api.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                        "api.properties was not found in test resources"
                );
            }

            PROPERTIES.load(input);

        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private ApiConfigReader() {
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

    public static String getBaseUrl() {
        return getRequiredProperty("base.url");
    }
}
