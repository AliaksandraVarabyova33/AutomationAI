package com.example.framework.web.pages;

import com.example.framework.web.base.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class ProductDetailPage extends BasePage {
    private static final String INFO = "//div[contains(@class,'product-information')]";

    private final By productInformation = By.xpath(INFO);
    private final By productName = By.xpath(INFO + "/h2");
    private final By productCategory = By.xpath(INFO + "/p[contains(normalize-space(),'Category:')]");
    private final By productPrice = By.xpath(INFO + "//span[contains(normalize-space(),'Rs.')]");
    private final By productAvailability = By.xpath(INFO + "/p[contains(normalize-space(),'Availability:')]");
    private final By productCondition = By.xpath(INFO + "/p[contains(normalize-space(),'Condition:')]");
    private final By productBrand = By.xpath(INFO + "/p[contains(normalize-space(),'Brand:')]");

    @Step("Is product detail page displayed")
    public boolean isProductDetailPageDisplayed() {
        return waitUntilElementIsDisplayed(productInformation).isDisplayed();
    }

    @Step("Is product name displayed")
    public boolean isProductNameDisplayed() {
        return waitUntilElementIsDisplayed(productName).isDisplayed();
    }

    @Step("Is product category displayed")
    public boolean isProductCategoryDisplayed() {
        return waitUntilElementIsDisplayed(productCategory).isDisplayed();
    }

    @Step("Is product price displayed")
    public boolean isProductPriceDisplayed() {
        return waitUntilElementIsDisplayed(productPrice).isDisplayed();
    }

    @Step("Is product availability displayed")
    public boolean isProductAvailabilityDisplayed() {
        return waitUntilElementIsDisplayed(productAvailability).isDisplayed();
    }

    @Step("Is product condition displayed")
    public boolean isProductConditionDisplayed() {
        return waitUntilElementIsDisplayed(productCondition).isDisplayed();
    }

    @Step("Is product brand displayed")
    public boolean isProductBrandDisplayed() {
        return waitUntilElementIsDisplayed(productBrand).isDisplayed();
    }
}
