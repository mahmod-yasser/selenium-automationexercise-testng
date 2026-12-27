package com.mahmodyasser.automationexercise.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

/**
 * Product listing pages: All Products, Searched Products, and the category/brand
 * listings, which all share the same heading + product-card markup.
 */
public class ProductsPage extends BasePage {

    public ProductsPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public void open() {
        driver.get(BASE + "/products");
        dismissAds();
    }

    /** e.g. "All Products", "Searched Products", "Women - Dress Products", "Brand - Polo Products". */
    public String listingHeading() {
        return text(By.cssSelector(".features_items h2.title"));
    }

    public int productCount() {
        dismissAds();
        // Wait for the listing heading, not a product card: a no-results
        // search legitimately has zero cards and must return 0, not time out.
        vis(By.cssSelector(".features_items h2.title"));
        return driver.findElements(By.cssSelector(
            ".features_items .product-image-wrapper")).size();
    }

    public String firstProductName() {
        return text(By.cssSelector(".features_items .productinfo p"));
    }

    /** Names of all listed products; empty when the listing has none. */
    public List<String> productNames() {
        vis(By.cssSelector(".features_items h2.title"));
        return driver.findElements(By.cssSelector(".features_items .productinfo p"))
            .stream().map(WebElement::getText).toList();
    }

    public void search(String term) {
        type(By.id("search_product"), term);
        click(By.id("submit_search"));
    }

    public void addToCartFromListing(int productId) {
        click(By.cssSelector(".productinfo a.add-to-cart[data-product-id='" + productId + "']"));
    }

    public void viewProduct(int productId) {
        click(By.cssSelector("a[href='/product_details/" + productId + "']"));
    }
}
