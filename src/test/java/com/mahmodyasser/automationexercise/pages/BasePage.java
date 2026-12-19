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
            String url = driver.getCurrentUrl();
            if (url != null && url.contains("#google_vignette")) {
                // Full-page vignette interstitial: reloads the CURRENT page
                // (the URL in the address bar), not necessarily the page the
                // last click was heading to, and can wipe a half-filled form.
                // Ad hosts are blocked in CI, so this is a rare fallback.
                driver.get(url.replace("#google_vignette", ""));
            }
            js().executeScript(
                "document.querySelectorAll('#google_vignette,iframe[title=\"Advertisement\"],[id^=\"aswift_\"],"
                    + "iframe[id^=\"google_ads\"],ins.adsbygoogle').forEach(e=>e.remove());");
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
        } catch (ElementNotInteractableException ex) {
            dismissAds();
            js().executeScript("arguments[0].scrollIntoView({block:'center'});", element);
            try {
                element.click();
            } catch (ElementNotInteractableException retryEx) {
                // JS click can hide a genuinely unclickable element: log every use.
                System.out.println("[JS-CLICK-FALLBACK] " + element + " : " + retryEx.getClass().getSimpleName());
                dismissAds();
                js().executeScript("arguments[0].click();", element);
            }
        }
    }

    protected void type(By by, String text) {
        WebElement element = vis(by);
        element.clear();
        element.sendKeys(text);
    }

    protected String text(By by) {
        // Site headings have inconsistent case/extra spaces in the DOM
        // (e.g. "BRAND -  Polo PRODUCTS"); collapse whitespace here and let
        // callers compare case-insensitively where it matters.
        return vis(by).getText().replaceAll("\\s+", " ").trim();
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

    /** Wait for navigation instead of reading the URL immediately after a click. */
    public boolean waitUrlContains(String part) {
        return wait.until(ExpectedConditions.urlContains(part));
    }

    public String title() {
        return driver.getTitle();
    }

    public boolean textVisible(String text) {
        // Case-insensitive (headings render as e.g. "ALL PRODUCTS" / "TEST CASES")
        // and any displayed match counts, in case a hidden duplicate exists.
        dismissAds();
        String lower = text.toLowerCase();
        By by = By.xpath("//*[contains(translate(normalize-space(text()),"
            + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + lower + "')]");
        return wait.until(d -> d.findElements(by).stream().anyMatch(WebElement::isDisplayed));
    }

    /** Visible page heading (h1/h2) containing text - not nav/header text. */
    public boolean headingVisible(String text) {
        dismissAds();
        String lower = text.toLowerCase();
        By by = By.xpath("//*[self::h1 or self::h2 or (self::li and contains(@class,'active'))][contains(translate(normalize-space(.),"
            + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + lower + "')]");
        return wait.until(d -> d.findElements(by).stream().anyMatch(WebElement::isDisplayed));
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
        // Link text is wrapped in <u>, so a[text()='View Cart'] never matches.
        click(By.cssSelector("#cartModal a[href='/view_cart']"));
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
        try {
            // Short wait: TC-51 asserts this is NOT shown for an invalid email,
            // so the full explicit wait would just burn time.
            return new WebDriverWait(driver, java.time.Duration.ofSeconds(3))
                .until(d -> d.findElements(By.id("success-subscribe")).stream()
                .anyMatch(WebElement::isDisplayed));
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    /** Browser-native validation message for the (type=email) subscription field. */
    public String subscriptionEmailValidationMessage() {
        Object message = vis(By.id("susbscribe_email")).getDomProperty("validationMessage");
        return message == null ? "" : message.toString();
    }
}
