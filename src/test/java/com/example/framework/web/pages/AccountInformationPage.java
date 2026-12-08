package com.example.framework.web.pages;

import com.example.framework.web.base.BasePage;
import com.example.framework.web.utils.ConfigReader;
import io.qameta.allure.Step;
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

    @Step("Is auto filled")
    public boolean isAutoFilled() {
        return autoFilled;
    }

    @Step("Is account created")
    public boolean isAccountCreated() {
        return accountCreated;
    }

    private By getTitleLocator(String title) {
        return By.xpath(String.format(titleLocator, title));
    }

    @Step("Select title")
    public AccountInformationPage selectTitle() {
        waitUntilElementIsDisplayed(getTitleLocator(ConfigReader.getTitle())).click();
        return this;
    }

    @Step("Get name")
    public String getName() {
        return driver.findElement(nameField).getAttribute("value");
    }

    @Step("Get email")
    public String getEmail() {
        return driver.findElement(emailField).getAttribute("value");
    }

    @Step("Verify auto filled values")
    public AccountInformationPage verifyAutoFilledValues(){
        autoFilled = getName().equals(ConfigReader.getSignUpName()) && getEmail().equals(ConfigReader.getSignUpEmail());
        return this;
    }

    @Step("Fill in password")
    public AccountInformationPage fillInPassword() {
        driver.findElement(passwordField).sendKeys((ConfigReader.getPassword()));
        return this;
    }

    @Step("Select day")
    public AccountInformationPage selectDay() {
        Select days = new Select(driver.findElement(daysList));
        days.selectByValue(ConfigReader.getDay());
        return this;
    }

    @Step("Select month")
    public AccountInformationPage selectMonth() {
        Select months = new Select(driver.findElement(monthsList));
        months.selectByValue(ConfigReader.getMonth());
        return this;
    }

    @Step("Select year")
    public AccountInformationPage selectYear() {
        Select years = new Select(driver.findElement(yearsList));
        years.selectByValue(ConfigReader.getYear());
        return this;
    }

    @Step("Check newsletter checkbox")
    public AccountInformationPage checkNewsletterCheckbox(){
        click(newstellerCheckbox);
        return this;
    }

    @Step("Check offers checkbox")
    public AccountInformationPage checkOffersCheckbox(){
        click(offersCheckbox);
        return this;
    }

    @Step("Enter account information")
    public AccountInformationPage enterAccountInformation(){
        return this.selectTitle()
                .fillInPassword()
                .selectDay()
                .selectMonth()
                .selectYear()
                .checkNewsletterCheckbox()
                .checkOffersCheckbox();
    }

    @Step("Fill in first name")
    public AccountInformationPage fillInFirstName(){
        driver.findElement(firstNameField).sendKeys((ConfigReader.getSignUpName()));
        return this;
    }

    @Step("Fill in last name")
    public AccountInformationPage fillInLastName(){
        driver.findElement(lastNameField).sendKeys((ConfigReader.getLastName()));
        return this;
    }

    @Step("Fill in address")
    public AccountInformationPage fillInAddress(){
        driver.findElement(addressField).sendKeys((ConfigReader.getAddress()));
        return this;
    }

    @Step("Select country")
    public AccountInformationPage selectCountry() {
        Select countries = new Select(driver.findElement(countryList));
        countries.selectByValue(ConfigReader.getCountry());
        return this;
    }

    @Step("Fill in state")
    public AccountInformationPage fillInState(){
        driver.findElement(stateField).sendKeys((ConfigReader.getState()));
        return this;
    }

    @Step("Fill in city")
    public AccountInformationPage fillInCity(){
        driver.findElement(cityField).sendKeys((ConfigReader.getCity()));
        return this;
    }

    @Step("Fill in zipcode")
    public AccountInformationPage fillInZipcode(){
        driver.findElement(zipcodeField).sendKeys((ConfigReader.getZipCode()));
        return this;
    }

    @Step("Fill in mobile number")
    public AccountInformationPage fillInMobileNumber(){
        driver.findElement(mobileNumberField).sendKeys((ConfigReader.getMobileNumber()));
        return this;
    }

    @Step("Enter address information")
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

    @Step("Create account")
    public AccountInformationPage createAccount(){
        click(createAccountButton);
        return this;
    }

    @Step("Verify account created")
    public AccountInformationPage verifyAccountCreated(){
        accountCreated = waitUntilElementIsDisplayed(accountCreatedMessage).isDisplayed();
        return this;
    }
}
