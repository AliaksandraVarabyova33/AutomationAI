package com.example.framework.pages;

import com.example.framework.base.BasePage;
import com.example.framework.utils.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;

public class AccountInformationPage extends BasePage {

    private boolean autoFilled;
    private boolean accountCreated;

    private final String titleLocator = "//input[@name='title' and @value='%s']";
    private final By nameField = By.xpath("//input[@id='name']");
    private final By emailField = By.xpath("//input[@id='email']");
    private final By passwordField = By.xpath("//input[@id='password']");
    private final By daysList = By.xpath("//select[@id='days']");
    private final By monthsList = By.xpath("//select[@id='months']");
    private final By yearsList = By.xpath("//select[@id='years']");
    private final By newstellerCheckbox = By.xpath("//input[@type='checkbox' and @id='newsletter']");
    private final By offersCheckbox = By.xpath("//input[@type='checkbox' and @id='optin']");
    private final By firstNameField = By.xpath("//input[@id='first_name']");
    private final By lastNameField = By.xpath("//input[@id='last_name']");
    private final By addressField = By.xpath("//input[@id='address1']");
    private final By countryList = By.xpath("//select[@id='country']");
    private final By stateField = By.xpath("//input[@id='state']");
    private final By cityField = By.xpath("//input[@id='city']");
    private final By zipcodeField = By.xpath("//input[@id='zipcode']");
    private final By mobileNumberField = By.xpath("//input[@id='mobile_number']");
    private final By createAccountButton = By.xpath("//button[@data-qa='create-account']");
    private final By accountCreatedMessage = By.xpath("//b[text()='Account Created!']");

    public boolean isAutoFilled() {
        return autoFilled;
    }

    public boolean isAccountCreated() {
        return accountCreated;
    }

    private By getTitleLocator(String title) {
        return By.xpath(String.format(titleLocator, title));
    }

    public AccountInformationPage selectTitle() {
        waitUntilElementIsDisplayed(getTitleLocator(ConfigReader.getTitle())).click();
        return this;
    }

    public String getName() {
        return driver.findElement(nameField).getAttribute("value");
    }

    public String getEmail() {
        return driver.findElement(emailField).getAttribute("value");
    }

    public AccountInformationPage verifyAutoFilledValues(){
        autoFilled = getName().equals(ConfigReader.getSignUpName()) && getEmail().equals(ConfigReader.getSignUpEmail());
        return this;
    }

    public AccountInformationPage fillInPassword() {
        driver.findElement(passwordField).sendKeys((ConfigReader.getPassword()));
        return this;
    }

    public AccountInformationPage selectDay() {
        Select days = new Select(driver.findElement(daysList));
        days.selectByValue(ConfigReader.getDay());
        return this;
    }

    public AccountInformationPage selectMonth() {
        Select months = new Select(driver.findElement(monthsList));
        months.selectByValue(ConfigReader.getMonth());
        return this;
    }

    public AccountInformationPage selectYear() {
        Select years = new Select(driver.findElement(yearsList));
        years.selectByValue(ConfigReader.getYear());
        return this;
    }

    public AccountInformationPage checkNewsletterCheckbox(){
        driver.findElement(newstellerCheckbox).click();
        return this;
    }

    public AccountInformationPage checkOffersCheckbox(){
        driver.findElement(offersCheckbox).click();
        return this;
    }

    public AccountInformationPage enterAccountInformation(){
        return this.selectTitle()
                .fillInPassword()
                .selectDay()
                .selectMonth()
                .selectYear()
                .checkNewsletterCheckbox()
                .checkOffersCheckbox();
    }

    public AccountInformationPage fillInFirstName(){
        driver.findElement(firstNameField).sendKeys((ConfigReader.getSignUpName()));
        return this;
    }

    public AccountInformationPage fillInLastName(){
        driver.findElement(lastNameField).sendKeys((ConfigReader.getLastName()));
        return this;
    }

    public AccountInformationPage fillInAddress(){
        driver.findElement(addressField).sendKeys((ConfigReader.getAddress()));
        return this;
    }

    public AccountInformationPage selectCountry() {
        Select countries = new Select(driver.findElement(countryList));
        countries.selectByValue(ConfigReader.getCountry());
        return this;
    }

    public AccountInformationPage fillInState(){
        driver.findElement(stateField).sendKeys((ConfigReader.getState()));
        return this;
    }

    public AccountInformationPage fillInCity(){
        driver.findElement(cityField).sendKeys((ConfigReader.getCity()));
        return this;
    }

    public AccountInformationPage fillInZipcode(){
        driver.findElement(zipcodeField).sendKeys((ConfigReader.getZipCode()));
        return this;
    }

    public AccountInformationPage fillInMobileNumber(){
        driver.findElement(mobileNumberField).sendKeys((ConfigReader.getMobileNumber()));
        return this;
    }

    public AccountInformationPage enterAddressInformation(){
        return this.fillInFirstName()
                .fillInLastName()
                .fillInAddress()
                .selectCountry()
                .fillInState()
                .fillInCity()
                .fillInZipcode()
                .fillInMobileNumber();
    }

    public AccountInformationPage createAccount(){
        driver.findElement(createAccountButton).click();
        return this;
    }

    public AccountInformationPage verifyAccountCreated(){
        accountCreated = waitUntilElementIsDisplayed(accountCreatedMessage).isDisplayed();
        return this;
    }
}
