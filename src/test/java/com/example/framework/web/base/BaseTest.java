package com.example.framework.web.base;

import com.example.framework.web.factory.DriverFactory;
import com.example.framework.web.factory.DriverManager;
import com.example.framework.web.utils.ConfigReader;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public abstract class BaseTest {
    @BeforeMethod
    public void setUp() {
        DriverManager.setDriver(
                DriverFactory.createDriver(ConfigReader.getBrowser())
        );

        DriverManager.getDriver()
                .manage()
                .window()
                .maximize();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
    }
}
