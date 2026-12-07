package com.example.framework.tests.web;

import com.example.framework.web.base.BaseTest;
import com.example.framework.web.pages.HomePage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Test
    public void loginWithCorrectEmailAndPassword() {
        HomePage homePage = new HomePage();

        boolean isLoggedInAsDisplayed = homePage
                .open()
                .navigateToLoginPage()
                .loginWithCredentials()
                .isLoggedInAsDisplayed();
        boolean isLoggedOut = homePage
                .logout()
                .isLoginHeaderDisplayed();

        Assert.assertTrue(isLoggedInAsDisplayed, "'Logged in as username' is not visible");
        Assert.assertTrue(isLoggedOut, "User is not logged out");
    }
}
