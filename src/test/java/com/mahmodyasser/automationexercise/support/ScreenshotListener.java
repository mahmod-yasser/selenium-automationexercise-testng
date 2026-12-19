package com.mahmodyasser.automationexercise.support;

import com.mahmodyasser.automationexercise.base.BaseTest;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Saves a screenshot to target/screenshots/ whenever a test fails. */
public class ScreenshotListener implements ITestListener {
    @Override
    public void onTestFailure(ITestResult result) {
        try {
            Object instance = result.getInstance();
            if (!(instance instanceof BaseTest)) return;
            WebDriver driver = ((BaseTest) instance).driver();
            if (driver == null) return;
            File shot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dir = Path.of("target", "screenshots");
            Files.createDirectories(dir);
            String name = result.getTestClass().getRealClass().getSimpleName()
                + "-" + result.getMethod().getMethodName() + "-" + System.currentTimeMillis() + ".png";
            Files.copy(shot.toPath(), dir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Screenshot saved: " + dir.resolve(name));
        } catch (Exception e) {
            System.out.println("Could not save failure screenshot: " + e.getMessage());
        }
    }
}
