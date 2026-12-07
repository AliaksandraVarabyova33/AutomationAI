package com.example.framework.api.models.response;

import com.example.framework.api.models.Brand;

public class GetBrandsResponse {

    private int responseCode;
    private Brand[] brands;

    public int getResponseCode() {
        return responseCode;
    }

    public Brand[] getBrands() {
        return brands;
    }

    public void setResponseCode(int responseCode) {
        this.responseCode = responseCode;
    }

    public void setBrands(Brand[] brands) {
        this.brands = brands;
    }
}

