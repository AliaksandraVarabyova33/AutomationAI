package com.example.framework.pages;

import com.example.framework.base.BasePage;
import com.example.framework.utils.ConfigReader;
import org.openqa.selenium.By;

public class LoginPage extends BasePage {

    private final By signUpNameInput = By.xpath("//input[@data-qa='signup-name']");
    private final By signUpEmailInput = By.xpath("//input[@data-qa='signup-email']");
    private final By signUpButton = By.xpath("//button[@data-qa='signup-button']");

    public LoginPage fillInSignUpName() {
        driver.findElement(signUpNameInput).sendKeys(ConfigReader.getSignUpName());
        return this;
    }

    public LoginPage fillInSignUpEmail() {
        driver.findElement(signUpEmailInput).sendKeys(ConfigReader.getSignUpEmail());
        return this;
    }

    public AccountInformationPage clickSignUpButton() {
        driver.findElement(signUpButton).click();
        return new AccountInformationPage();
    }

    public AccountInformationPage enterSignUpCredentials() {
        return this.fillInSignUpName()
                .fillInSignUpEmail()
                .clickSignUpButton();
    }

}
