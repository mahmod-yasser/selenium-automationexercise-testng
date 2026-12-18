package com.mahmodyasser.automationexercise.tests;

import com.mahmodyasser.automationexercise.base.BaseTest;
import com.mahmodyasser.automationexercise.pages.ContactPage;
import com.mahmodyasser.automationexercise.pages.HomePage;
import com.mahmodyasser.automationexercise.support.TestAccount;
import org.testng.Assert;
import org.testng.annotations.Test;

/** TC-AE-32..35: home subscription, contact form, scroll down/up arrow. */
public class SubscriptionContactScrollTest extends BaseTest {

    private HomePage home() {
        return new HomePage(driver, wait);
    }

    @Test(priority = 1, description = "TC-AE-32 Subscribe with a valid email from the home page footer")
    public void subscriptionOnHomePage() {
        HomePage home = home();
        home.openHome();
        home.subscribe("subscriber_" + System.currentTimeMillis() + "@test.com");
        Assert.assertTrue(home.subscriptionSuccessText().contains("You have been successfully subscribed!"),
            "Subscription success message not shown on home page");
    }

    @Test(priority = 2, description = "TC-AE-33 Contact Us form submits, shows success, back home works")
    public void contactUsForm() {
        ContactPage contact = new ContactPage(driver, wait);
        contact.open();
        Assert.assertTrue(contact.getInTouchHeadingVisible(), "'Get In Touch' heading not visible");
        contact.submitForm(TestAccount.NAME, TestAccount.EMAIL,
            "Automation practice enquiry",
            "Hello, this message was sent by an automated Selenium practice test.");
        Assert.assertTrue(contact.successText().contains("Success! Your details have been submitted successfully."),
            "Contact success message not shown");
        contact.clickHome();
        Assert.assertTrue(home().sliderHeadingVisible(), "Home page slider not visible after back-home");
    }

    @Test(priority = 3, description = "TC-AE-34 Scroll down to the footer subscription section")
    public void scrollDownShowsSubscription() {
        HomePage home = home();
        home.openHome();
        home.scrollToBottom();
        Assert.assertTrue(home.subscriptionHeadingVisible(), "Subscription heading not visible after scrolling down");
        Assert.assertTrue(home.textVisible("Get the most recent updates from our site"),
            "Subscription footer text not visible after scrolling down");
    }

    @Test(priority = 4, description = "TC-AE-35 Scroll-up arrow returns to the top of the home page")
    public void scrollUpArrowReturnsToTop() {
        HomePage home = home();
        home.openHome();
        home.scrollToBottom();
        home.clickScrollUpArrow();
        home.waitScrolledToTop();
        Assert.assertTrue(home.sliderHeadingVisible(), "Slider heading not visible after scrolling up");
    }
}
