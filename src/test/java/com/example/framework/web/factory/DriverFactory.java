package com.example.framework.web.factory;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

public class DriverFactory {
    private static final String HEADLESS_PROPERTY = "headless";
    private static final String WINDOW_SIZE = "--window-size=1920,1080";

    private DriverFactory() {
    }

    public static WebDriver createDriver(String browser) {
        if (browser == null || browser.isBlank()) {
            throw new IllegalArgumentException(
                    "Browser name must not be empty"
            );
        }

        boolean headless = Boolean.getBoolean(HEADLESS_PROPERTY);

        return switch (browser.trim().toLowerCase()) {
            case "chrome" -> new ChromeDriver(chromeOptions(headless));
            case "firefox" -> new FirefoxDriver(firefoxOptions(headless));
            case "edge" -> new EdgeDriver(edgeOptions(headless));

            default -> throw new IllegalArgumentException(
                    "Unsupported browser: " + browser
                            + ". Supported browsers: chrome, firefox, edge"
            );
        };
    }

    private static ChromeOptions chromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new", WINDOW_SIZE,
                    "--no-sandbox", "--disable-dev-shm-usage");
        }
        return options;
    }

    private static EdgeOptions edgeOptions(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments("--headless=new", WINDOW_SIZE,
                    "--no-sandbox", "--disable-dev-shm-usage");
        }
        return options;
    }

    private static FirefoxOptions firefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless", "--width=1920", "--height=1080");
        }
        return options;
    }
}
