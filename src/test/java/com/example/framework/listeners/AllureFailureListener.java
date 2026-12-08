package com.example.framework.listeners;

import com.example.framework.web.factory.DriverManager;
import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;

/**
 * Registered via META-INF/services/org.testng.ITestNGListener. On a failed UI test attaches a screenshot,
 * the current URL and the page source to the Allure report. API tests have no driver and are skipped.
 */
public class AllureFailureListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver;
        try {
            driver = DriverManager.getDriver();
        } catch (IllegalStateException e) {
            return;
        }

        try {
            Allure.attachment("Page URL", "text/plain", driver.getCurrentUrl());
            Allure.attachment("Page source", "text/html", driver.getPageSource(), AttachmentOptions.withFileExtension("html"));
            if (driver instanceof TakesScreenshot screenshotDriver) {
                Allure.attachment("Screenshot", "image/png",
                        new ByteArrayInputStream(screenshotDriver.getScreenshotAs(OutputType.BYTES)),
                        AttachmentOptions.withFileExtension("png"));
            }
        } catch (WebDriverException e) {
            System.out.println("Could not capture failure diagnostics: " + e.getMessage());
        }
    }
}
