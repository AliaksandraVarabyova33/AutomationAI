package com.example.framework.web.pages;

import com.example.framework.web.base.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class ProductsPage extends BasePage {
    private final By productsList = By.xpath("//div[contains(@class,'features_items')]");
    private final By firstViewProductLink = By.xpath("(//div[@class='features_items']//a[contains(@href,'/product_details/')])[1]");

    @Step("Is products list displayed")
    public boolean isProductsListDisplayed() {
        return waitUntilElementIsDisplayed(productsList).isDisplayed();
    }

    @Step("View first product")
    public ProductDetailPage viewFirstProduct() {
        click(firstViewProductLink);
        return new ProductDetailPage();
    }
}
