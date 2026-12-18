package com.mahmodyasser.automationexercise.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Contact Us page: "Get In Touch" form, success banner, back-home button. */
public class ContactPage extends BasePage {

    public ContactPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public void open() {
        driver.get(BASE + "/contact_us");
        dismissAds();
    }

    public boolean getInTouchHeadingVisible() {
        return vis(By.xpath("//h2[text()='Get In Touch']")).isDisplayed();
    }

    /** Submit the form and accept the browser confirmation alert the site raises. */
    public void submitForm(String name, String email, String subject, String message) {
        type(By.cssSelector("input[data-qa='name']"), name);
        type(By.cssSelector("input[data-qa='email']"), email);
        type(By.cssSelector("input[data-qa='subject']"), subject);
        type(By.cssSelector("textarea[data-qa='message']"), message);
        click(By.cssSelector("input[data-qa='submit-button']"));
        wait.until(ExpectedConditions.alertIsPresent()).accept();
    }

    public String successText() {
        return text(By.cssSelector("div.status.alert.alert-success"));
    }

    public void clickHome() {
        click(By.xpath("//span[contains(text(),'Home')]/parent::a"));
        try {
            wait.until(d -> !d.getCurrentUrl().contains("/contact_us"));
        } catch (org.openqa.selenium.TimeoutException e) {
            // Ad vignette can swallow the navigation; clear it and go home directly.
            dismissAds();
            driver.get(BASE);
        }
    }
}
