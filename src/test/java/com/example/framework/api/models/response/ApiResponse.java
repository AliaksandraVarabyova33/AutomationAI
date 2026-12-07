package com.example.framework.api.models.response;

public class ApiResponse {

    private int responseCode;
    private String message;

    public int getResponseCode() {
        return responseCode;
    }

    public String getMessage() {
        return message;
    }

    public void setResponseCode(int responseCode) {
        this.responseCode = responseCode;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
