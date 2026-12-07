package com.example.framework.api.services;

import com.example.framework.api.client.ApiClient;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class ProductService extends ApiClient {

    private static final String PRODUCTS_ENDPOINT = "/productsList";

    public Response getProducts(){
        return sendWithRetry(() -> given()
                .spec(requestSpec)
                .when()
                .get(PRODUCTS_ENDPOINT));
    }

    public Response postProduct(){
        return sendWithRetry(() -> given()
                .spec(requestSpec)
                .when()
                .post(PRODUCTS_ENDPOINT));
    }
}
