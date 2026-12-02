package com.example.framework.tests;

import com.example.framework.base.BaseTest;
import com.example.framework.pages.AccountInformationPage;
import com.example.framework.pages.HomePage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SignUpTest extends BaseTest {

    @Test
    public void registerNewUser(){
        HomePage homePage = new HomePage();
        AccountInformationPage accountPage = homePage
                .open()
                .navigateToLoginPage()
                .enterSignUpCredentials()
                .enterAccountInformation()
                .enterAddressInformation()
                .verifyAutoFilledValues()
                .createAccount()
                .verifyAccountCreated();

        Assert.assertTrue(accountPage.isAutoFilled());
        Assert.assertTrue(accountPage.isAccountCreated());

    }
}
