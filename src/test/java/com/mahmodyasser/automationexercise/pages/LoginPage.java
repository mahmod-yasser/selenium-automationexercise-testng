package com.mahmodyasser.automationexercise.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Signup / Login page plus the registration form and account created/deleted screens. */
public class LoginPage extends BasePage {

    public LoginPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public void open() {
        driver.get(BASE + "/login");
        dismissAds();
    }

    public boolean loginHeadingVisible() {
        return vis(By.xpath("//h2[text()='Login to your account']")).isDisplayed();
    }

    public boolean signupHeadingVisible() {
        return vis(By.xpath("//h2[text()='New User Signup!']")).isDisplayed();
    }

    public void signup(String name, String email) {
        type(By.cssSelector("input[data-qa='signup-name']"), name);
        type(By.cssSelector("input[data-qa='signup-email']"), email);
        click(By.cssSelector("button[data-qa='signup-button']"));
    }

    public String signupErrorText() {
        return text(By.xpath("//p[contains(text(),'Email Address already exist!')]"));
    }

    public void login(String email, String password) {
        type(By.cssSelector("input[data-qa='login-email']"), email);
        type(By.cssSelector("input[data-qa='login-password']"), password);
        click(By.cssSelector("button[data-qa='login-button']"));
    }

    public String loginErrorText() {
        return text(By.xpath("//p[text()='Your email or password is incorrect!']"));
    }

    /** Browser-native validation message for the (required) login email field. */
    public String loginEmailValidationMessage() {
        Object message = vis(By.cssSelector("input[data-qa='login-email']"))
            .getDomProperty("validationMessage");
        return message == null ? "" : message.toString();
    }

    /** Fill the full "Enter Account Information" registration form and create the account. */
    public void fillRegistrationForm(String password) {
        vis(By.xpath("//b[text()='Enter Account Information']"));
        click(By.cssSelector("input#id_gender1"));
        type(By.cssSelector("input[data-qa='password']"), password);
        selectByValue(By.cssSelector("select[data-qa='days']"), "10");
        selectByVisibleText(By.cssSelector("select[data-qa='months']"), "May");
        selectByValue(By.cssSelector("select[data-qa='years']"), "1995");
        type(By.cssSelector("input[data-qa='first_name']"), "Mahmod");
        type(By.cssSelector("input[data-qa='last_name']"), "QA");
        type(By.cssSelector("input[data-qa='address']"), "123 Test Street");
        selectByVisibleText(By.cssSelector("select[data-qa='country']"), "India");
        type(By.cssSelector("input[data-qa='state']"), "Cairo");
        type(By.cssSelector("input[data-qa='city']"), "Cairo");
        type(By.cssSelector("input[data-qa='zipcode']"), "12345");
        type(By.cssSelector("input[data-qa='mobile_number']"), "01000000000");
        click(By.cssSelector("button[data-qa='create-account']"));
    }

    public String accountCreatedText() {
        return text(By.cssSelector("h2[data-qa='account-created']"));
    }

    public String accountDeletedText() {
        return text(By.cssSelector("h2[data-qa='account-deleted']"));
    }

    public void clickContinue() {
        click(By.cssSelector("a[data-qa='continue-button']"));
    }
}
