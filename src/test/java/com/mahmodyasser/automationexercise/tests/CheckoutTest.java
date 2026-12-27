package com.mahmodyasser.automationexercise.tests;

import com.mahmodyasser.automationexercise.base.BaseTest;
import com.mahmodyasser.automationexercise.pages.CartPage;
import com.mahmodyasser.automationexercise.pages.CheckoutPage;
import com.mahmodyasser.automationexercise.pages.HomePage;
import com.mahmodyasser.automationexercise.pages.LoginPage;
import com.mahmodyasser.automationexercise.pages.ProductsPage;
import com.mahmodyasser.automationexercise.support.TestAccount;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * TC-AE-42..46, 53: checkout, ending with account deletion. Independent:
 * registers its own unique account in @BeforeClass, so it runs standalone.
 */
public class CheckoutTest extends BaseTest {
    private final String email = "checkout_" + System.currentTimeMillis() + "@test.com";
    private boolean accountCreated;
    private boolean accountDeleted;

    @BeforeClass(alwaysRun = true)
    public void registerOwnAccount() {
        HomePage home = home(); home.openHome(); home.clickNav("/login");
        LoginPage login = new LoginPage(driver, wait);
        login.signup(TestAccount.NAME, email);
        login.fillRegistrationForm(TestAccount.PASSWORD);
        accountCreated = true; // right after Create Account click
        login.clickContinue();
        home.logout();
    }

    private HomePage home() {
        return new HomePage(driver, wait);
    }

    private CheckoutPage checkout() {
        return new CheckoutPage(driver, wait);
    }

    @Test(priority = 1, description = "TC-AE-42 Login, add product, proceed to checkout")
    public void loginAddProductAndProceedToCheckout() {
        LoginPage login = new LoginPage(driver, wait);
        login.open();
        login.login(email, TestAccount.PASSWORD);
        Assert.assertTrue(home().loggedInAsText().contains(TestAccount.NAME),
            "Not logged in as " + TestAccount.NAME);

        ProductsPage products = new ProductsPage(driver, wait);
        products.open();
        products.addToCartFromListing(1); // Blue Top, Rs. 500
        Assert.assertEquals(products.cartModalTitle(), "Added!");
        products.viewCartFromModal();

        CartPage cart = new CartPage(driver, wait);
        Assert.assertTrue(cart.hasItem("Blue Top"), "Blue Top not in cart before checkout");
        cart.proceedToCheckout();
        Assert.assertTrue(cart.waitUrlContains("/checkout"),
            "Expected checkout page, was " + cart.currentUrl());
    }

    @Test(priority = 2, dependsOnMethods = "loginAddProductAndProceedToCheckout",
        description = "TC-AE-43 Verify address details and order review on checkout")
    public void verifyAddressDetailsAndOrderReview() {
        CheckoutPage checkout = checkout();
        Assert.assertTrue(checkout.addressDetailsHeadingVisible(), "'Address Details' heading not visible");
        Assert.assertTrue(checkout.reviewOrderHeadingVisible(), "'Review Your Order' heading not visible");
        String address = checkout.deliveryAddressText();
        Assert.assertTrue(address.contains(TestAccount.NAME), "Delivery name missing: " + address);
        Assert.assertTrue(address.contains("123 Test Street"), "Delivery street missing: " + address);
        Assert.assertTrue(address.contains("Cairo"), "Delivery city missing: " + address);
        String review = checkout.orderReviewText();
        Assert.assertTrue(review.contains("Blue Top"), "Blue Top missing from order review: " + review);
        Assert.assertTrue(review.contains("Rs. 500"), "Total missing from order review: " + review);
    }

    @Test(priority = 3, dependsOnMethods = "verifyAddressDetailsAndOrderReview",
        description = "TC-AE-53 Billing address matches the registered address")
    public void billingAddressMatchesRegisteredAddress() {
        String billing = checkout().billingAddressText();
        Assert.assertTrue(billing.contains(TestAccount.NAME), "Billing name missing: " + billing);
        Assert.assertTrue(billing.contains("123 Test Street"), "Billing street missing: " + billing);
        Assert.assertTrue(billing.contains("Cairo"), "Billing city missing: " + billing);
    }

    @Test(priority = 4, dependsOnMethods = "billingAddressMatchesRegisteredAddress",
        description = "TC-AE-44 Place order and submit the payment form")
    public void placeOrderAndPay() {
        CheckoutPage checkout = checkout();
        checkout.enterCommentAndPlaceOrder("Automated practice order - please ignore.");
        Assert.assertTrue(checkout.waitUrlContains("/payment"),
            "Expected payment page, was " + checkout.currentUrl());
        checkout.pay(TestAccount.NAME, "4111111111111111", "123", "12", "2030");
        Assert.assertTrue(checkout.orderPlacedText().equalsIgnoreCase("Order Placed!"),
            "Payment should place the order, was: " + checkout.orderPlacedText());
    }

    @Test(priority = 5, dependsOnMethods = "placeOrderAndPay",
        description = "TC-AE-45 Order placed confirmation with download-invoice link")
    public void orderPlacedWithInvoiceLink() {
        CheckoutPage checkout = checkout();
        Assert.assertTrue(checkout.orderPlacedText().equalsIgnoreCase("Order Placed!"), "Was: " + checkout.orderPlacedText());
        Assert.assertTrue(checkout.confirmationText().contains("Congratulations!"),
            "Order confirmation message not shown");
        Assert.assertTrue(checkout.downloadInvoiceHref().contains("download_invoice"),
            "Download Invoice link missing or wrong: " + checkout.downloadInvoiceHref());
        checkout.clickContinue();
        Assert.assertTrue(home().sliderHeadingVisible(), "Home page not shown after Continue");
    }

    @Test(priority = 6, dependsOnMethods = "orderPlacedWithInvoiceLink",
        description = "TC-AE-46 Delete account (cleanup)")
    public void deleteAccount() {
        home().deleteAccount();
        LoginPage login = new LoginPage(driver, wait);
        Assert.assertTrue(login.accountDeletedText().equalsIgnoreCase("Account Deleted!"), "Was: " + login.accountDeletedText());
        accountDeleted = true; // only after deletion is confirmed
        login.clickContinue();
    }

    @AfterClass(alwaysRun = true)
    public void deleteAccountCleanup() {
        if (!accountCreated || accountDeleted || driver == null) return;
        try {
            home().openHome();
            if (driver.findElements(org.openqa.selenium.By.cssSelector(".shop-menu a[href='/delete_account']")).isEmpty()) {
                LoginPage login = new LoginPage(driver, wait); login.open(); login.login(email, TestAccount.PASSWORD);
            }
            home().deleteAccount();
            new LoginPage(driver, wait).clickContinue();
        } catch (Exception e) {
            System.err.println("Account cleanup failed: " + e);
        }
    }
}
