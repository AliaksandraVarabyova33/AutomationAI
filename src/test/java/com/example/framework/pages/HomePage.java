package com.example.framework.pages;

import com.example.framework.base.BasePage;
import com.example.framework.utils.ConfigReader;
import org.openqa.selenium.By;


public class HomePage extends BasePage {
    private final String url;

    private final By homePageSlider = By.xpath("//section[@id=\"slider\"]");
    private final By homeLink = By.xpath("//a[normalize-space()='Home']");
    private final By loginLink = By.xpath("//a[normalize-space()='Signup / Login']");

    private final By loggedInAsLabel = By.xpath("//a[contains(normalize-space(),'Logged in as')]");
    private final By deleteAccountLink = By.xpath("//a[@href='/delete_account']");

    public boolean isLoggedInAsDisplayed() {
        return waitUntilElementIsDisplayed(loggedInAsLabel).isDisplayed();
    }

    public AccountDeletedPage deleteAccount() {
        waitUntilElementIsDisplayed(deleteAccountLink).click();
        return new AccountDeletedPage();
    }

    public HomePage() {
        super();
        this.url = ConfigReader.getBaseUrl();
    }

    public HomePage open(){
        driver.get(url);
        return this;
    }

    public LoginPage navigateToLoginPage(){
        driver.findElement(loginLink).click();
        return new LoginPage();
    }

    public boolean isHomePageSliderDisplayed(){
        return waitUntilElementIsDisplayed(homePageSlider).isDisplayed();
    }

    public boolean isHomeLinkActive(){
        return waitUntilElementIsDisplayed(homeLink).getCssValue("color").equals("rgba(255, 165, 0, 1)");
    }

}
