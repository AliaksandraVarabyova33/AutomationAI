package com.example.framework.web.pages;

import com.example.framework.web.base.BasePage;
import com.example.framework.web.utils.ConfigReader;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class LoginPage extends BasePage {

    private final By signUpNameInput = By.xpath("//input[@data-qa='signup-name']");
    private final By signUpEmailInput = By.xpath("//input[@data-qa='signup-email']");
    private final By signUpButton = By.xpath("//button[@data-qa='signup-button']");

    private final By loginHeader = By.xpath("//div[@class='login-form']//h2[normalize-space()='Login to your account']");
    private final By loginEmailInput = By.xpath("//input[@data-qa='login-email']");
    private final By loginPasswordInput = By.xpath("//input[@data-qa='login-password']");
    private final By loginButton = By.xpath("//button[@data-qa='login-button']");

    @Step("Is login header displayed")
    public boolean isLoginHeaderDisplayed() {
        return waitUntilElementIsDisplayed(loginHeader).isDisplayed();
    }

    @Step("Fill in login email")
    public LoginPage fillInLoginEmail() {
        waitUntilElementIsDisplayed(loginEmailInput).sendKeys(ConfigReader.getLoginEmail());
        return this;
    }

    @Step("Fill in login password")
    public LoginPage fillInLoginPassword() {
        driver.findElement(loginPasswordInput).sendKeys(ConfigReader.getPassword());
        return this;
    }

    @Step("Click login button")
    public HomePage clickLoginButton() {
        click(loginButton);
        return new HomePage();
    }

    @Step("Login with credentials")
    public HomePage loginWithCredentials() {
        return this.fillInLoginEmail()
                .fillInLoginPassword()
                .clickLoginButton();
    }

    @Step("Fill in sign up name")
    public LoginPage fillInSignUpName() {
        driver.findElement(signUpNameInput).sendKeys(ConfigReader.getSignUpName());
        return this;
    }

    @Step("Fill in sign up email")
    public LoginPage fillInSignUpEmail() {
        driver.findElement(signUpEmailInput).sendKeys(ConfigReader.getSignUpEmail());
        return this;
    }

    @Step("Click sign up button")
    public AccountInformationPage clickSignUpButton() {
        click(signUpButton);
        return new AccountInformationPage();
    }

    @Step("Enter sign up credentials")
    public AccountInformationPage enterSignUpCredentials() {
        return this.fillInSignUpName()
                .fillInSignUpEmail()
                .clickSignUpButton();
    }

}
