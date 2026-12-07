package com.example.framework.tests.api;

import com.example.framework.api.models.response.ApiResponse;
import com.example.framework.api.services.ProductService;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;

public class ProductsTest {

    private ProductService productService;

    @BeforeClass
    public void setup() {
        productService = new ProductService();
    }

    @Test(groups = "api", description = "API 1: GET all products list returns responseCode 200 and products")
    public void getProducts() {
        productService.getProducts()
                .then()
                .assertThat()
                .statusCode(200)
                .body("responseCode", equalTo(200))
                .body(matchesJsonSchemaInClasspath("schemas/products-list-schema.json"));
    }

    @Test(groups = "api", description = "API 2: POST to products list is not supported (responseCode 405)")
    public void postToProductsListIsNotSupported() {
        Response response = productService.postProduct();

        // the site reports the real status in the body; HTTP status stays 200
        response.then()
                .assertThat()
                .statusCode(200);

        ApiResponse body = response.as(ApiResponse.class);
        Assert.assertEquals(body.getResponseCode(), 405);
        Assert.assertEquals(body.getMessage(), "This request method is not supported.");
    }
}
