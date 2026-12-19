package com.mahmodyasser.automationexercise.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Shopping cart table: per-row price/quantity/total, remove item, proceed to checkout. */
public class CartPage extends BasePage {

    public CartPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public void open() {
        driver.get(BASE + "/view_cart");
        dismissAds();
    }

    public boolean cartTableVisible() {
        return vis(By.cssSelector("table#cart_info_table")).isDisplayed();
    }

    public boolean emptyCartMessageVisible() {
        return vis(By.id("empty_cart")).isDisplayed();
    }

    private By rowBy(String productName) {
        return By.xpath("//table[@id='cart_info_table']//tr"
            + "[.//td[@class='cart_description']//a[contains(text(),\"" + productName + "\")]]");
    }

    public boolean hasItem(String productName) {
        dismissAds();
        wait.until(d -> !d.findElements(By.cssSelector("table#cart_info_table, #empty_cart")).isEmpty());
        return !driver.findElements(rowBy(productName)).isEmpty();
    }

    /** Quantity in cart, 0 if the product is not there. */
    public int quantityOf(String productName) {
        dismissAds();
        wait.until(d -> !d.findElements(By.cssSelector("table#cart_info_table, #empty_cart")).isEmpty());
        if (driver.findElements(rowBy(productName)).isEmpty()) return 0;
        return Integer.parseInt(rowQuantity(productName));
    }

    public String rowPrice(String productName) {
        return text(By.xpath(rowXpath(productName) + "//td[@class='cart_price']/p"));
    }

    public String rowQuantity(String productName) {
        return text(By.xpath(rowXpath(productName) + "//td[@class='cart_quantity']/button"));
    }

    public String rowTotal(String productName) {
        return text(By.xpath(rowXpath(productName) + "//td[@class='cart_total']/p"));
    }

    public void removeItem(String productName) {
        click(By.xpath(rowXpath(productName) + "//a[contains(@class,'cart_quantity_delete')]"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(rowBy(productName)));
    }

    public void clickEmptyCartProductsLink() {
        click(By.cssSelector("#empty_cart a[href='/products']"));
    }

    /** Prompt shown when a guest tries to check out. */
    public String guestCheckoutPromptText() {
        return text(By.xpath("//div[@id='checkoutModal']//p[contains(text(),'Register / Login')]"));
    }

    public void continueOnCartFromCheckoutModal() {
        click(By.xpath("//div[@id='checkoutModal']//button[contains(text(),'Continue On Cart')]"));
    }

    public void proceedToCheckout() {
        click(By.cssSelector("a.btn.check_out"));
    }

    private String rowXpath(String productName) {
        return "//table[@id='cart_info_table']//tr"
            + "[.//td[@class='cart_description']//a[contains(text(),\"" + productName + "\")]]";
    }
}
