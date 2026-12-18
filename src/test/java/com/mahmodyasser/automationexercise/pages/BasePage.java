package com.mahmodyasser.automationexercise.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

/**
 * Shared page-object plumbing: explicit waits, ad-overlay removal (the site's
 * Google vignette/ads intercept clicks), JS-click fallback, and the site-wide
 * header, cart modal and footer subscription widget.
 */
public abstract class BasePage {
    protected static final String BASE = "https://www.automationexercise.com";

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    /** Remove ad overlays that intercept clicks on this site. */
    public void dismissAds() {
        try {
            js().executeScript(
                "document.querySelectorAll('#google_vignette,iframe[title=\"Advertisement\"],[id^=\"aswift_\"]')"
                    + ".forEach(e=>e.remove());");
        } catch (Exception ignored) {
        }
    }

    protected JavascriptExecutor js() {
        return (JavascriptExecutor) driver;
    }

    protected WebElement vis(By by) {
        dismissAds();
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected List<WebElement> visAll(By by) {
        dismissAds();
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(by));
    }

    protected void click(By by) {
        dismissAds();
        clickElement(wait.until(ExpectedConditions.elementToBeClickable(by)));
    }

    protected void clickElement(WebElement element) {
        dismissAds();
        js().executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        try {
            element.click();
        } catch (ElementNotInteractableException ex) { // incl. ElementClickInterceptedException
            dismissAds();
            js().executeScript("arguments[0].click();", element);
        }
    }

    protected void type(By by, String text) {
        WebElement element = vis(by);
        element.clear();
        element.sendKeys(text);
    }

    protected String text(By by) {
        return vis(by).getText().trim();
    }

    protected void selectByValue(By by, String value) {
        new Select(vis(by)).selectByValue(value);
    }

    protected void selectByVisibleText(By by, String text) {
        new Select(vis(by)).selectByVisibleText(text);
    }

    public void openHome() {
        driver.get(BASE);
        dismissAds();
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    public String title() {
        return driver.getTitle();
    }

    public boolean textVisible(String text) {
        return vis(By.xpath("//*[contains(normalize-space(text()),'" + text + "')]")).isDisplayed();
    }

    // --- Site-wide header ---
    public String loggedInAsText() {
        return text(By.xpath("//a[contains(text(),'Logged in as')]"));
    }

    public void logout() {
        click(By.cssSelector(".shop-menu a[href='/logout']"));
    }

    public void deleteAccount() {
        click(By.cssSelector(".shop-menu a[href='/delete_account']"));
    }

    // --- "Added!" cart modal (products listing, detail page, recommended items) ---
    public String cartModalTitle() {
        return text(By.cssSelector("#cartModal h4.modal-title"));
    }

    public void viewCartFromModal() {
        click(By.xpath("//div[@id='cartModal']//a[text()='View Cart']"));
    }

    public void continueShoppingFromModal() {
        click(By.cssSelector("#cartModal button.close-modal"));
    }

    public boolean waitCartModalHidden() {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("cartModal")));
    }

    // --- Footer subscription widget (present on home, cart and most pages) ---
    public void subscribe(String email) {
        type(By.id("susbscribe_email"), email);
        click(By.id("subscribe"));
    }

    public String subscriptionSuccessText() {
        return text(By.id("success-subscribe"));
    }

    public boolean subscriptionSuccessVisible() {
        dismissAds();
        return driver.findElements(By.id("success-subscribe")).stream()
            .anyMatch(WebElement::isDisplayed);
    }

    /** Browser-native validation message for the (type=email) subscription field. */
    public String subscriptionEmailValidationMessage() {
        Object message = vis(By.id("susbscribe_email")).getDomProperty("validationMessage");
        return message == null ? "" : message.toString();
    }
}
