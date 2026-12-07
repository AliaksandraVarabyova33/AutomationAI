package com.example.framework.tests.web;

import com.example.framework.web.base.BaseTest;
import com.example.framework.web.pages.HomePage;
import com.example.framework.web.pages.ProductDetailPage;
import com.example.framework.web.pages.ProductsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ProductsTest extends BaseTest {

    @Test
    public void verifyAllProductsAndProductDetailPage() {
        HomePage homePage = new HomePage();

        ProductsPage productsPage = homePage
                .open()
                .navigateToProductsPage();
        boolean isProductsListDisplayed = productsPage.isProductsListDisplayed();

        ProductDetailPage detailPage = productsPage.viewFirstProduct();
        boolean isDetailPageDisplayed = detailPage.isProductDetailPageDisplayed();
        boolean isNameDisplayed = detailPage.isProductNameDisplayed();
        boolean isCategoryDisplayed = detailPage.isProductCategoryDisplayed();
        boolean isPriceDisplayed = detailPage.isProductPriceDisplayed();
        boolean isAvailabilityDisplayed = detailPage.isProductAvailabilityDisplayed();
        boolean isConditionDisplayed = detailPage.isProductConditionDisplayed();
        boolean isBrandDisplayed = detailPage.isProductBrandDisplayed();

        Assert.assertTrue(isProductsListDisplayed, "Products list is not visible");
        Assert.assertTrue(isDetailPageDisplayed, "Product detail page is not displayed");
        Assert.assertTrue(isNameDisplayed, "Product name is not visible");
        Assert.assertTrue(isCategoryDisplayed, "Product category is not visible");
        Assert.assertTrue(isPriceDisplayed, "Product price is not visible");
        Assert.assertTrue(isAvailabilityDisplayed, "Product availability is not visible");
        Assert.assertTrue(isConditionDisplayed, "Product condition is not visible");
        Assert.assertTrue(isBrandDisplayed, "Product brand is not visible");
    }
}
