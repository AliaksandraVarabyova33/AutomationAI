package com.example.framework.api.client;

import com.example.framework.api.utils.ApiConfigReader;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.parsing.Parser;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Set;
import java.util.function.Supplier;

public class ApiClient {

    private static final Set<Integer> OVERLOAD_STATUSES = Set.of(502, 503, 504);
    private static final int MAX_RETRIES = 3;
    private static final long BASE_DELAY_MS = 1500;

    static {
        // automationexercise.com returns JSON bodies with a text/html content type
        RestAssured.registerParser("text/html", Parser.JSON);
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    protected final RequestSpecification requestSpec;

    public ApiClient() {
        requestSpec = new RequestSpecBuilder()
                .setBaseUri(ApiConfigReader.getBaseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();
    }

    /**
     * Sends the request and repeats it while the site answers 502/503/504 (overload), with a growing pause.
     */
    protected Response sendWithRetry(Supplier<Response> request) {
        Response response = request.get();

        for (int attempt = 0; attempt < MAX_RETRIES && OVERLOAD_STATUSES.contains(response.getStatusCode()); attempt++) {
            System.out.printf("API RETRY (site overloaded, HTTP %d): attempt %d of %d%n",
                    response.statusCode(), attempt, MAX_RETRIES);
            try {
                Thread.sleep(BASE_DELAY_MS * attempt);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while waiting to retry API request", e);
            }
            response = request.get();
        }
        return response;
    }
}
