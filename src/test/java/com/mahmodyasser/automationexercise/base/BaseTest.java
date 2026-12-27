package com.mahmodyasser.automationexercise.base;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import java.time.Duration;

/**
 * One headless Chrome per test class. Run headed with -Dheadless=false.
 * CHROME_BIN / CHROME_PROXY env vars are honoured for restricted networks.
 */
public class BaseTest {

    /** Google ad hosts: vignette interstitials intercept navigation in CI. */
    private static final String BLOCKED_AD_HOSTS = String.join(",",
            "MAP pagead2.googlesyndication.com 127.0.0.1",
            "MAP googleads.g.doubleclick.net 127.0.0.1",
            "MAP tpc.googlesyndication.com 127.0.0.1",
            "MAP www.googletagservices.com 127.0.0.1");

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        if (!"false".equalsIgnoreCase(System.getProperty("headless", "true"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage",
                "--window-size=1920,1080", "--disable-notifications",
                "--host-resolver-rules=" + BLOCKED_AD_HOSTS);
        String proxy = System.getenv("CHROME_PROXY");
        if (proxy != null && !proxy.isBlank()) {
            options.addArguments("--proxy-server=" + proxy, "--ignore-certificate-errors");
        }
        String bin = System.getenv("CHROME_BIN");
        if (bin != null && !bin.isBlank()) {
            options.setBinary(bin);
        }
        driver = new ChromeDriver(options);
        // Explicit waits only: mixing implicit + explicit waits is unpredictable.
        wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    /** Current driver, for the screenshot-on-failure listener. */
    public WebDriver driver() {
        return driver;
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
