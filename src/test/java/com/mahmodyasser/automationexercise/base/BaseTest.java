package com.mahmodyasser.automationexercise.base;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.*;
import java.time.Duration;
public class BaseTest {
    protected WebDriver driver; protected WebDriverWait wait;
    @BeforeClass(alwaysRun=true) public void setUp() {
        ChromeOptions o=new ChromeOptions();
        if(!"false".equalsIgnoreCase(System.getProperty("headless","true"))) o.addArguments("--headless=new");
        o.addArguments("--no-sandbox","--disable-dev-shm-usage","--window-size=1920,1080","--disable-notifications",
            // Block Google ad hosts: vignette interstitials intercept navigation in CI.
            "--host-resolver-rules=MAP pagead2.googlesyndication.com 127.0.0.1,MAP googleads.g.doubleclick.net 127.0.0.1,MAP tpc.googlesyndication.com 127.0.0.1,MAP www.googletagservices.com 127.0.0.1");
        String proxy=System.getenv("CHROME_PROXY"); if(proxy!=null&&!proxy.isBlank()) o.addArguments("--proxy-server="+proxy,"--ignore-certificate-errors");
        String bin=System.getenv("CHROME_BIN"); if(bin!=null&&!bin.isBlank()) o.setBinary(bin);
        driver=new ChromeDriver(o);
        // Explicit waits only: mixing implicit + explicit waits is unpredictable.
        wait=new WebDriverWait(driver,Duration.ofSeconds(25));
    }
    public WebDriver driver() { return driver; }
    @AfterClass(alwaysRun=true) public void tearDown(){ if(driver!=null) driver.quit(); }
    /** Remove ad overlays that intercept clicks on this site. */
    protected void dismissAds() {
        try { ((JavascriptExecutor)driver).executeScript(
          "document.querySelectorAll('#google_vignette,iframe[title=\"Advertisement\"],[id^=\"aswift_\"]').forEach(e=>e.remove());");
        } catch(Exception ignored){}
    }
}
