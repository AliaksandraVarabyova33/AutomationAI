package com.example.framework.retry;

import com.example.framework.web.factory.DriverManager;
import org.openqa.selenium.WebDriver;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Re-runs a failed test only when the failure was caused by the site's "heavy load" page.
 * Any other failure is reported as is.
 */
public class SiteOverloadRetryAnalyzer implements IRetryAnalyzer {

    private static final int MAX_RETRIES = 2;
    private int attempt = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (attempt >= MAX_RETRIES || !isCausedByOverload()) {
            return false;
        }
        attempt++;
        System.out.printf("RETRY (site overloaded): %s, attempt %d of %d%n",
                result.getMethod().getQualifiedName(), attempt, MAX_RETRIES);
        return true;
    }

    private boolean isCausedByOverload() {
        // TestNG calls retry() before @AfterMethod, so the browser is still open here
        try {
            WebDriver driver = DriverManager.getDriver();
            return SiteOverload.isOverloadPage(driver.getPageSource());
        } catch (RuntimeException e) {
            return false;
        }
    }
}
