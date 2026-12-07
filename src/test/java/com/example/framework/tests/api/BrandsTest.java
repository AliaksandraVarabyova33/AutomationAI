package com.example.framework.tests.api;

import com.example.framework.api.models.Brand;
import com.example.framework.api.models.response.GetBrandsResponse;
import com.example.framework.api.services.BrandService;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public class BrandsTest {

    private BrandService brandService;

    @BeforeClass
    public void setup() {
        brandService = new BrandService();
    }

    @Test(groups = "api", description = "API 3: GET all brands list returns responseCode 200 and brands")
    public void getBrands() {
        Response response = brandService.getBrands();

        response.then()
                .assertThat()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/brands-list-schema.json"));

        GetBrandsResponse body = response.as(GetBrandsResponse.class);
        Assert.assertEquals(body.getResponseCode(), 200);
        Assert.assertTrue(body.getBrands().length > 0, "Brands list is empty");
        for (Brand brand : body.getBrands()) {
            Assert.assertFalse(brand.getBrand().isBlank(), "Brand with id " + brand.getId() + " has no name");
        }
    }
}
