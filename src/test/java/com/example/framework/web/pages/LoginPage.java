package com.example.framework.web.pages;

import com.example.framework.web.base.BasePage;
import com.example.framework.web.utils.ConfigReader;
import org.openqa.selenium.By;

public class LoginPage extends BasePage {

    private final By signUpNameInput = By.xpath("//input[@data-qa='signup-name']");
    private final By signUpEmailInput = By.xpath("//input[@data-qa='signup-email']");
    private final By signUpButton = By.xpath("//button[@data-qa='signup-button']");

    private final By loginHeader = By.xpath("//div[@class='login-form']//h2[normalize-space()='Login to your account']");
    private final By loginEmailInput = By.xpath("//input[@data-qa='login-email']");
    private final By loginPasswordInput = By.xpath("//input[@data-qa='login-password']");
    private final By loginButton = By.xpath("//button[@data-qa='login-button']");

    public boolean isLoginHeaderDisplayed() {
        return waitUntilElementIsDisplayed(loginHeader).isDisplayed();
    }

    public LoginPage fillInLoginEmail() {
        waitUntilElementIsDisplayed(loginEmailInput).sendKeys(ConfigReader.getLoginEmail());
        return this;
    }

    public LoginPage fillInLoginPassword() {
        driver.findElement(loginPasswordInput).sendKeys(ConfigReader.getPassword());
        return this;
    }

    public HomePage clickLoginButton() {
        click(loginButton);
        return new HomePage();
    }

    public HomePage loginWithCredentials() {
        return this.fillInLoginEmail()
                .fillInLoginPassword()
                .clickLoginButton();
    }

    public LoginPage fillInSignUpName() {
        driver.findElement(signUpNameInput).sendKeys(ConfigReader.getSignUpName());
        return this;
    }

    public LoginPage fillInSignUpEmail() {
        driver.findElement(signUpEmailInput).sendKeys(ConfigReader.getSignUpEmail());
        return this;
    }

    public AccountInformationPage clickSignUpButton() {
        click(signUpButton);
        return new AccountInformationPage();
    }

    public AccountInformationPage enterSignUpCredentials() {
        return this.fillInSignUpName()
                .fillInSignUpEmail()
                .clickSignUpButton();
    }

}
