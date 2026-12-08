package com.example.framework.web.base;

import com.example.framework.web.factory.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public abstract class BasePage {
    protected final WebDriver driver;

    private static final Duration WAIT_TIMEOUT  = Duration.ofSeconds(10);
    private static final Duration AD_WAIT_TIMEOUT = Duration.ofSeconds(5);

    // Google "vignette" interstitial: a fixed full-page <ins> that wraps an aswift_N iframe
    // containing a "Close ad" button (#dismiss-button). Sometimes nested one level deeper (#ad_iframe).
    private static final By AD_FRAME = By.xpath("//ins[@data-vignette-loaded='true']//iframe[starts-with(@id,'aswift_')]");
    private static final By AD_NESTED_FRAME = By.xpath("//iframe[@id='ad_iframe']");
    private static final By AD_DISMISS_BUTTON = By.xpath("//*[@id='dismiss-button']");

    protected BasePage(){
        this.driver = DriverManager.getDriver();
    }

    protected WebElement waitUntilElementIsDisplayed(By locator){
        WebDriverWait wait = new WebDriverWait(driver, WAIT_TIMEOUT);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Clicks the element once it is clickable. If an ad popup intercepts the click,
     * the popup is closed and the click is retried once. No cost when no popup appears.
     */
    protected void click(By locator) {
        WebDriverWait wait = new WebDriverWait(driver, WAIT_TIMEOUT);
        try {
            wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        } catch (ElementClickInterceptedException e) {
            dismissAdIfPresent();
            WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
            // in-page ad iframes (e.g. sticky/anchor ads) can still overlap the target: bring it to the viewport centre
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", element);
            wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        }
    }

    /**
     * Selects a dropdown option by value. If an ad intercepts the click, the popup is closed,
     * the dropdown is scrolled to the viewport centre and the selection is retried once.
     */
    protected void selectByValue(By locator, String value) {
        WebDriverWait wait = new WebDriverWait(driver, WAIT_TIMEOUT);
        try {
            new Select(wait.until(ExpectedConditions.elementToBeClickable(locator))).selectByValue(value);
        } catch (ElementClickInterceptedException e) {
            dismissAdIfPresent();
            WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", element);
            new Select(element).selectByValue(value);
        }
    }

    /** Closes the ad popup if it is shown; does nothing if it does not appear. */
    protected void dismissAdIfPresent() {
        WebDriverWait wait = new WebDriverWait(driver, AD_WAIT_TIMEOUT);
        try {
            wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(AD_FRAME));
            try {
                if (driver.findElements(AD_DISMISS_BUTTON).isEmpty()) {
                    wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(AD_NESTED_FRAME));
                }
                wait.until(ExpectedConditions.elementToBeClickable(AD_DISMISS_BUTTON)).click();
            } finally {
                driver.switchTo().defaultContent();
            }
            wait.until(ExpectedConditions.invisibilityOfElementLocated(AD_FRAME));
        } catch (TimeoutException ignored) {
            // popup did not appear (or is already gone)
        }
    }
}
