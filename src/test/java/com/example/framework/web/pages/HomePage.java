package com.example.framework.web.pages;

import com.example.framework.web.base.BasePage;
import com.example.framework.web.utils.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.support.Color;


public class HomePage extends BasePage {
    private final String url;

    private final By homePageSlider = By.xpath("//section[@id=\"slider\"]");
    private final By homeLink = By.xpath("//a[normalize-space()='Home']");
    private final By loginLink = By.xpath("//a[normalize-space()='Signup / Login']");

    private final By productsLink = By.xpath("//a[@href='/products']");
    private final By loggedInAsLabel = By.xpath("//a[contains(normalize-space(),'Logged in as')]");
    private final By logoutLink = By.xpath("//a[@href='/logout']");

    public boolean isLoggedInAsDisplayed() {
        return waitUntilElementIsDisplayed(loggedInAsLabel).isDisplayed();
    }

    public LoginPage logout() {
        click(logoutLink);
        return new LoginPage();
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
        click(loginLink);
        return new LoginPage();
    }

    public ProductsPage navigateToProductsPage(){
        click(productsLink);
        return new ProductsPage();
    }

    public boolean isHomePageSliderDisplayed(){
        return waitUntilElementIsDisplayed(homePageSlider).isDisplayed();
    }

    public boolean isHomeLinkActive(){
        // Chrome returns rgba(...), Firefox returns rgb(...): compare as colors, not as strings
        Color actual = Color.fromString(waitUntilElementIsDisplayed(homeLink).getCssValue("color"));
        return actual.equals(Color.fromString("rgba(255, 165, 0, 1)"));
    }

}
