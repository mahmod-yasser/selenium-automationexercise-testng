package com.mahmodyasser.automationexercise.tests;
import com.mahmodyasser.automationexercise.base.BaseTest;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.Test;
/** AutomationExercise E2E practice suite (sequential). Cases: TEST_CASES.md */
public class AutomationExerciseTest extends BaseTest {
    private static final String BASE="https://www.automationexercise.com";
    private static final String NAME="Mahmod QA";
    private static final String EMAIL="qa_"+System.currentTimeMillis()+"@test.com";
    private static final String PASS="Test@1234";
    private WebElement vis(By b){dismissAds();return wait.until(ExpectedConditions.visibilityOfElementLocated(b));}
    private void click(By b){dismissAds();WebElement e=wait.until(ExpectedConditions.elementToBeClickable(b));
        ((JavascriptExecutor)driver).executeScript("arguments[0].scrollIntoView({block:'center'});",e);
        try{e.click();}catch(ElementClickInterceptedException ex){dismissAds();
            ((JavascriptExecutor)driver).executeScript("arguments[0].click();",e);}}
    private void type(By b,String t){WebElement e=vis(b);e.clear();e.sendKeys(t);}

    @Test(priority=1,description="TC-AE-01 Register new user, verify Account Created + Logged in as")
    public void registerNewUser() {
        driver.get(BASE); dismissAds();
        Assert.assertTrue(driver.getTitle().contains("Automation Exercise"));
        click(By.cssSelector("a[href='/login']"));
        Assert.assertTrue(vis(By.xpath("//h2[text()='New User Signup!']")).isDisplayed());
        type(By.cssSelector("input[data-qa='signup-name']"),NAME);
        type(By.cssSelector("input[data-qa='signup-email']"),EMAIL);
        click(By.cssSelector("button[data-qa='signup-button']"));
        Assert.assertTrue(vis(By.xpath("//b[text()='Enter Account Information']")).isDisplayed());
        click(By.cssSelector("input#id_gender1"));
        type(By.cssSelector("input[data-qa='password']"),PASS);
        new Select(vis(By.cssSelector("select[data-qa='days']"))).selectByValue("10");
        new Select(vis(By.cssSelector("select[data-qa='months']"))).selectByVisibleText("May");
        new Select(vis(By.cssSelector("select[data-qa='years']"))).selectByValue("1995");
        type(By.cssSelector("input[data-qa='first_name']"),"Mahmod");
        type(By.cssSelector("input[data-qa='last_name']"),"QA");
        type(By.cssSelector("input[data-qa='address1']"),"123 Test Street");
        new Select(vis(By.cssSelector("select[data-qa='country']"))).selectByVisibleText("India");
        type(By.cssSelector("input[data-qa='state']"),"Cairo");
        type(By.cssSelector("input[data-qa='city']"),"Cairo");
        type(By.cssSelector("input[data-qa='zipcode']"),"12345");
        type(By.cssSelector("input[data-qa='mobile_number']"),"01000000000");
        click(By.cssSelector("button[data-qa='create-account']"));
        Assert.assertEquals(vis(By.cssSelector("h2[data-qa='account-created']")).getText().trim(),"Account Created!");
        click(By.cssSelector("a[data-qa='continue-button']"));
        Assert.assertTrue(vis(By.xpath("//a[contains(text(),'Logged in as')]")).getText().contains(NAME));
    }
    @Test(priority=2,dependsOnMethods="registerNewUser",description="TC-AE-02 Logout then valid login")
    public void validLogin() {
        click(By.cssSelector("a[href='/logout']"));
        Assert.assertTrue(vis(By.xpath("//h2[text()='Login to your account']")).isDisplayed());
        type(By.cssSelector("input[data-qa='login-email']"),EMAIL);
        type(By.cssSelector("input[data-qa='login-password']"),PASS);
        click(By.cssSelector("button[data-qa='login-button']"));
        Assert.assertTrue(vis(By.xpath("//a[contains(text(),'Logged in as')]")).getText().contains(NAME));
    }
    @Test(priority=3,dependsOnMethods="validLogin",description="TC-AE-03 Search Blue Top and add to cart")
    public void searchAndAddToCart() {
        click(By.cssSelector("a[href='/products']"));
        Assert.assertTrue(vis(By.xpath("//h2[text()='All Products']")).isDisplayed());
        type(By.id("search_product"),"Blue Top");
        click(By.id("submit_search"));
        Assert.assertTrue(vis(By.xpath("//h2[text()='Searched Products']")).isDisplayed());
        Assert.assertEquals(vis(By.xpath("(//div[@class='productinfo text-center']/p)[1]")).getText().trim(),"Blue Top");
        click(By.cssSelector("a.add-to-cart[data-product-id='1']"));
        Assert.assertEquals(vis(By.cssSelector("#cartModal h4.modal-title")).getText().trim(),"Added!");
        click(By.xpath("//div[@id='cartModal']//a[text()='View Cart']"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/view_cart"));
    }
    @Test(priority=4,dependsOnMethods="searchAndAddToCart",description="TC-AE-04 Verify cart name/price/qty/total")
    public void verifyCart() {
        Assert.assertTrue(vis(By.cssSelector("table#cart_info_table")).isDisplayed());
        Assert.assertEquals(vis(By.cssSelector("td.cart_description h4 a")).getText().trim(),"Blue Top");
        Assert.assertEquals(vis(By.cssSelector("td.cart_price p")).getText().trim(),"Rs. 500");
        Assert.assertEquals(vis(By.cssSelector("td.cart_quantity button.disabled")).getText().trim(),"1");
        Assert.assertEquals(vis(By.cssSelector("td.cart_total p.cart_total_price")).getText().trim(),"Rs. 500");
    }
    @Test(priority=5,dependsOnMethods="verifyCart",description="TC-AE-05 Invalid login shows error")
    public void invalidLogin() {
        click(By.cssSelector("a[href='/logout']"));
        type(By.cssSelector("input[data-qa='login-email']"),EMAIL);
        type(By.cssSelector("input[data-qa='login-password']"),"WrongPass123");
        click(By.cssSelector("button[data-qa='login-button']"));
        Assert.assertTrue(vis(By.xpath("//p[text()='Your email or password is incorrect!']")).isDisplayed());
    }
    @Test(priority=6,dependsOnMethods="invalidLogin",description="TC-AE-06 Delete account cleanup")
    public void deleteAccount() {
        type(By.cssSelector("input[data-qa='login-email']"),EMAIL);
        type(By.cssSelector("input[data-qa='login-password']"),PASS);
        click(By.cssSelector("button[data-qa='login-button']"));
        vis(By.xpath("//a[contains(text(),'Logged in as')]"));
        click(By.cssSelector("a[href='/delete_account']"));
        Assert.assertTrue(vis(By.xpath("//b[text()='Account Deleted!']")).isDisplayed());
    }
}
