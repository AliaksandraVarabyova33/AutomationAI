package com.example.framework.sandbox;

import com.google.gson.internal.bind.util.ISO8601Utils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {

        List<TestCase> testCases = new ArrayList<>();

        testCases.add(new TestCase("TC-001", "Login"));
        testCases.add(new TestCase("TC-002", "Registration"));
        testCases.add(new TestCase("TC-001", "Login"));
        testCases.add(new TestCase("TC-003", "Logout"));

        Set<TestCase> set = new HashSet<>(testCases);
        System.out.println(set.size());
        for (TestCase tc: set){
            System.out.println(tc.getId());
        }
    }
}
