package com.example.framework.sandbox;

import java.util.Objects;

public class TestCase {


    public TestCase(String id, String name) {
        this.id = id;
        this.name = name;
    }

    private String id;
    private String name;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        TestCase testCase = (TestCase) o;
        return Objects.equals(id, testCase.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    public String getName() {
        return name;
    }

    public String getId() {
        return id;
    }
}
