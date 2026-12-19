package com.mahmodyasser.automationexercise.tests;

import com.mahmodyasser.automationexercise.base.BaseTest;
import com.mahmodyasser.automationexercise.pages.HomePage;
import com.mahmodyasser.automationexercise.pages.LoginPage;
import com.mahmodyasser.automationexercise.support.TestAccount;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

/**
 * TC-AE-36..41, 52: account lifecycle on this class's own registered account
 * (unique email per run via TestAccount), deleted in @AfterClass cleanup.
 * CheckoutTest registers and deletes a separate account of its own.
 */
public class AuthAccountTest extends BaseTest {
    private boolean registered;

    private HomePage home() {
        return new HomePage(driver, wait);
    }

    private LoginPage login() {
        return new LoginPage(driver, wait);
    }

    /** Start from a known state: logged out, on the login page. */
    private LoginPage openLoginLoggedOut() {
        home().openHome();
        if (!driver.findElements(org.openqa.selenium.By.cssSelector(".shop-menu a[href='/logout']")).isEmpty()) {
            home().logout();
        }
        LoginPage login = login();
        login.open();
        return login;
    }

    @Test(priority = 1, description = "TC-AE-36 Register a new user with a unique email")
    public void registerNewUser() {
        HomePage home = home();
        home.openHome();
        Assert.assertTrue(home.title().contains("Automation Exercise"));
        home.clickNav("/login");
        LoginPage login = login();
        Assert.assertTrue(login.signupHeadingVisible(), "'New User Signup!' heading not visible");
        login.signup(TestAccount.NAME, TestAccount.EMAIL);
        login.fillRegistrationForm(TestAccount.PASSWORD);
        registered = true; // set right after Create Account click so cleanup always runs
        Assert.assertTrue(login.accountCreatedText().equalsIgnoreCase("Account Created!"), "Was: " + login.accountCreatedText());
        login.clickContinue();
        Assert.assertTrue(home.loggedInAsText().contains(TestAccount.NAME),
            "Not logged in as " + TestAccount.NAME);
    }

    @Test(priority = 2, dependsOnMethods = "registerNewUser",
        description = "TC-AE-37 Register with an existing email shows an error")
    public void registerWithExistingEmail() {
        LoginPage login = openLoginLoggedOut();
        Assert.assertTrue(login.signupHeadingVisible(), "'New User Signup!' heading not visible");
        login.signup(TestAccount.NAME, TestAccount.EMAIL);
        Assert.assertTrue(login.signupErrorText().contains("Email Address already exist!"),
            "Existing-email error not shown");
    }

    @Test(priority = 3,
        description = "TC-AE-38 Login with a wrong password shows an error")
    public void invalidLogin() {
        LoginPage login = openLoginLoggedOut();
        login.login(TestAccount.EMAIL, "WrongPass123");
        Assert.assertEquals(login.loginErrorText(), "Your email or password is incorrect!");
    }

    @Test(priority = 4,
        description = "TC-AE-39 Login with empty fields is blocked by browser validation")
    public void emptyLogin() {
        LoginPage login = openLoginLoggedOut();
        login.login("", "");
        Assert.assertTrue(login.waitUrlContains("/login"),
            "Empty login should stay on the login page, was " + login.currentUrl());
        Assert.assertFalse(login.loginEmailValidationMessage().isBlank(),
            "Expected a browser validation message for the empty email field");
    }

    @Test(priority = 5, dependsOnMethods = "registerNewUser",
        description = "TC-AE-40 Login with valid credentials")
    public void validLogin() {
        openLoginLoggedOut().login(TestAccount.EMAIL, TestAccount.PASSWORD);
        Assert.assertTrue(home().loggedInAsText().contains(TestAccount.NAME),
            "Not logged in as " + TestAccount.NAME);
    }

    @Test(priority = 6, dependsOnMethods = "registerNewUser",
        description = "TC-AE-41 Logout returns to the login page")
    public void logout() {
        openLoginLoggedOut().login(TestAccount.EMAIL, TestAccount.PASSWORD);
        home().logout();
        Assert.assertTrue(login().loginHeadingVisible(), "'Login to your account' heading not visible");
    }

    @Test(priority = 7,
        description = "TC-AE-52 Login with an unknown email shows an error")
    public void loginWithUnknownEmailShowsError() {
        LoginPage login = openLoginLoggedOut();
        login.login("unknown_" + System.currentTimeMillis() + "@test.com", TestAccount.PASSWORD);
        Assert.assertEquals(login.loginErrorText(), "Your email or password is incorrect!");
    }

    @AfterClass(alwaysRun = true)
    public void deleteAccountCleanup() {
        if (!registered || driver == null) return;
        try {
            home().openHome();
            if (driver.findElements(org.openqa.selenium.By.cssSelector(".shop-menu a[href='/delete_account']")).isEmpty()) {
                LoginPage login = login(); login.open(); login.login(TestAccount.EMAIL, TestAccount.PASSWORD);
            }
            home().deleteAccount();
            new LoginPage(driver, wait).clickContinue();
        } catch (Exception e) {
            System.err.println("Account cleanup failed: " + e);
        }
    }
}
