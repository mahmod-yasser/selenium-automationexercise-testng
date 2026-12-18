package com.mahmodyasser.automationexercise.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Single product page: details, quantity add-to-cart, and the review form. */
public class ProductDetailPage extends BasePage {

    public ProductDetailPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public void open(int productId) {
        driver.get(BASE + "/product_details/" + productId);
        dismissAds();
    }

    public String productName() {
        return text(By.cssSelector(".product-information h2"));
    }

    public String categoryText() {
        return text(By.xpath("//div[@class='product-information']//p[contains(text(),'Category:')]"));
    }

    public String priceText() {
        return text(By.cssSelector(".product-information span span"));
    }

    public String availabilityText() {
        return text(By.xpath("//div[@class='product-information']//p[contains(.,'Availability:')]"));
    }

    public String conditionText() {
        return text(By.xpath("//div[@class='product-information']//p[contains(.,'Condition:')]"));
    }

    public String brandText() {
        return text(By.xpath("//div[@class='product-information']//p[contains(.,'Brand:')]"));
    }

    public String quantityValue() {
        Object value = vis(By.id("quantity")).getDomProperty("value");
        return value == null ? "" : value.toString();
    }

    public boolean addToCartButtonVisible() {
        return vis(By.cssSelector(".product-information button.cart")).isDisplayed();
    }

    public void setQuantityAndAddToCart(int quantity) {
        type(By.id("quantity"), String.valueOf(quantity));
        click(By.cssSelector(".product-information button.cart"));
    }

    public void submitReview(String name, String email, String review) {
        type(By.id("name"), name);
        type(By.id("email"), email);
        type(By.id("review"), review);
        click(By.id("button-review"));
    }

    public String reviewSuccessText() {
        return text(By.xpath("//*[contains(text(),'Thank you for your review.')]"));
    }
}
