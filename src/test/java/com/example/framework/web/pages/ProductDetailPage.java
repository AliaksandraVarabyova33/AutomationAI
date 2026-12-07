package com.example.framework.web.pages;

import com.example.framework.web.base.BasePage;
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

    public boolean isProductDetailPageDisplayed() {
        return waitUntilElementIsDisplayed(productInformation).isDisplayed();
    }

    public boolean isProductNameDisplayed() {
        return waitUntilElementIsDisplayed(productName).isDisplayed();
    }

    public boolean isProductCategoryDisplayed() {
        return waitUntilElementIsDisplayed(productCategory).isDisplayed();
    }

    public boolean isProductPriceDisplayed() {
        return waitUntilElementIsDisplayed(productPrice).isDisplayed();
    }

    public boolean isProductAvailabilityDisplayed() {
        return waitUntilElementIsDisplayed(productAvailability).isDisplayed();
    }

    public boolean isProductConditionDisplayed() {
        return waitUntilElementIsDisplayed(productCondition).isDisplayed();
    }

    public boolean isProductBrandDisplayed() {
        return waitUntilElementIsDisplayed(productBrand).isDisplayed();
    }
}
