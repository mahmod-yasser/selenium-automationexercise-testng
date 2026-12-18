package com.mahmodyasser.automationexercise.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Checkout (address details + order review), payment form, and order-placed screen. */
public class CheckoutPage extends BasePage {

    public CheckoutPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public boolean addressDetailsHeadingVisible() {
        return textVisible("Address Details");
    }

    public boolean reviewOrderHeadingVisible() {
        return textVisible("Review Your Order");
    }

    public String deliveryAddressText() {
        return text(By.id("address_delivery"));
    }

    public String billingAddressText() {
        return text(By.id("address_invoice"));
    }

    public String orderReviewText() {
        // Checkout review table has no cart_info_table id (that's the cart page).
        return text(By.cssSelector("#cart_items table"));
    }

    public void enterCommentAndPlaceOrder(String comment) {
        type(By.cssSelector("textarea[name='message']"), comment);
        click(By.cssSelector("a[href='/payment']"));
    }

    public void pay(String nameOnCard, String cardNumber, String cvc, String expiryMonth, String expiryYear) {
        type(By.cssSelector("input[data-qa='name-on-card']"), nameOnCard);
        type(By.cssSelector("input[data-qa='card-number']"), cardNumber);
        type(By.cssSelector("input[data-qa='cvc']"), cvc);
        type(By.cssSelector("input[data-qa='expiry-month']"), expiryMonth);
        type(By.cssSelector("input[data-qa='expiry-year']"), expiryYear);
        click(By.cssSelector("button[data-qa='pay-button']"));
    }

    public String orderPlacedText() {
        return text(By.cssSelector("h2[data-qa='order-placed']"));
    }

    public String confirmationText() {
        return text(By.xpath("//p[contains(text(),'Congratulations! Your order has been confirmed!')]"));
    }

    public String downloadInvoiceHref() {
        String href = vis(By.cssSelector("a[href^='/download_invoice']")).getDomAttribute("href");
        return href == null ? "" : href;
    }

    public void clickContinue() {
        click(By.cssSelector("a[data-qa='continue-button']"));
    }
}
