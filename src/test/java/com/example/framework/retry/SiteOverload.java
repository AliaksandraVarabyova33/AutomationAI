package com.example.framework.retry;

public final class SiteOverload {

    public static final String MARKER = "This website is under heavy load";

    private SiteOverload() {
    }

    public static boolean isOverloadPage(String pageSource) {
        return pageSource != null && pageSource.contains(MARKER);
    }
}
