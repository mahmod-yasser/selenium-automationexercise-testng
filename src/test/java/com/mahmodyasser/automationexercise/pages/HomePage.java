package com.mahmodyasser.automationexercise.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

/** Home page: header nav, category/brand sidebar, recommended items, scroll arrow. */
public class HomePage extends BasePage {

    public HomePage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public boolean sliderHeadingVisible() {
        // Carousel slides rotate; any displayed slide heading counts.
        dismissAds();
        return wait.until(d -> d.findElements(By.cssSelector(".carousel-inner h2")).stream()
            .anyMatch(e -> e.isDisplayed()
                && e.getText().contains("Full-Fledged practice website for Automation Engineers")));
    }

    /** Click a header nav link by href, e.g. "/products", "/view_cart", "/login". */
    public void clickNav(String href) {
        click(By.cssSelector(".shop-menu a[href='" + href + "']"));
    }

    /** Expand a sidebar category (Women/Men/Kids) and open one subcategory page. */
    public void openCategory(String category, String subcategoryHref) {
        click(By.xpath("//div[@id='accordian']//a[@href='#" + category + "']"));
        click(By.cssSelector("#" + category + " a[href='" + subcategoryHref + "']"));
    }

    public List<String> brandNames() {
        // Sidebar entries render as "(6)\nPOLO": strip the count, keep the name.
        return visAll(By.cssSelector(".brands-name ul li a")).stream()
            .map(e -> e.getText().replaceAll("\\(\\d+\\)", "").replaceAll("\\s+", " ").trim())
            .toList();
    }

    public void openBrand(String brand) {
        click(By.cssSelector(".brands-name a[href='/brand_products/" + brand + "']"));
    }

    /**
     * Add the first recommended item to the cart and return its product name.
     * The carousel auto-rotates, so the first item in the DOM is clicked via JS
     * for determinism instead of whichever slide happens to be active.
     */
    public String firstRecommendedName() {
        dismissAds();
        return vis(By.cssSelector(".recommended_items .productinfo"))
            .findElement(By.tagName("p")).getText().trim();
    }

    public String addFirstRecommendedToCart() {
        dismissAds();
        WebElement item = vis(By.cssSelector(".recommended_items .productinfo"));
        String name = item.findElement(By.tagName("p")).getText().trim();
        WebElement addButton = item.findElement(By.cssSelector("a.add-to-cart"));
        dismissAds();
        js().executeScript("arguments[0].click();", addButton);
        return name;
    }

    public void scrollToBottom() {
        dismissAds();
        js().executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    /** Full text of the footer subscription widget (heading + blurb + form). */
    public String subscriptionWidgetText() {
        return text(By.xpath("//div[contains(@class,'single-widget')]"
            + "[.//h2[normalize-space()='Subscription']]"));
    }

    public boolean subscriptionHeadingVisible() {
        return vis(By.xpath("//div[@class='single-widget']//h2[text()='Subscription']")).isDisplayed();
    }

    public void clickScrollUpArrow() {
        click(By.id("scrollUp"));
    }

    public void waitScrolledToTop() {
        wait.until(d -> ((Number) js().executeScript("return window.scrollY;")).longValue() < 100);
    }
}
