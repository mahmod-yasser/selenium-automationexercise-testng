package com.mahmodyasser.automationexercise.tests;

import com.mahmodyasser.automationexercise.base.BaseTest;
import com.mahmodyasser.automationexercise.pages.HomePage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** TC-AE-01..07: homepage load and every header nav link (guest, independent). */
public class HomeNavigationTest extends BaseTest {

    private HomePage home() {
        return new HomePage(driver, wait);
    }

    @Test(priority = 1, description = "TC-AE-01 Homepage loads with title and slider heading")
    public void homepageLoads() {
        HomePage home = home();
        home.openHome();
        Assert.assertTrue(home.title().contains("Automation Exercise"),
            "Unexpected title: " + home.title());
        Assert.assertTrue(home.sliderHeadingVisible(), "Slider heading not visible");
    }

    @DataProvider(name = "navLinks")
    public Object[][] navLinks() {
        return new Object[][]{
            // href, expected URL part, expected page heading/text
            {"/products", "/products", "All Products"},          // TC-AE-02
            {"/view_cart", "/view_cart", "Shopping Cart"},       // TC-AE-03
            {"/login", "/login", "Login to your account"},       // TC-AE-04
            {"/test_cases", "/test_cases", "Test Cases"},        // TC-AE-05
            {"/api_list", "/api_list", "APIs List"},             // TC-AE-06
            {"/contact_us", "/contact_us", "Get In Touch"},      // TC-AE-07
        };
    }

    @Test(priority = 2, dataProvider = "navLinks",
        description = "TC-AE-02..07 Header nav link opens the right page (data-driven)")
    public void navLinkOpensPage(String href, String urlPart, String expectedText) {
        HomePage home = home();
        home.openHome();
        home.clickNav(href);
        Assert.assertTrue(home.waitUrlContains(urlPart),
            "Expected URL to contain " + urlPart + " but was " + home.currentUrl());
        // Heading-scoped: "Test Cases" also appears in the nav, so a whole-page
        // text search would pass even if the page itself failed to load.
        Assert.assertTrue(home.headingVisible(expectedText),
            "Expected page heading not visible: " + expectedText);
    }
}
