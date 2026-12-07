package com.example.framework.api.services;

import com.example.framework.api.client.ApiClient;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class BrandService extends ApiClient {

    private static final String BRANDS_ENDPOINT = "/brandsList";

    public Response getBrands(){
        return sendWithRetry(() -> given()
                .spec(requestSpec)
                .when()
                .get(BRANDS_ENDPOINT));
    }
}
