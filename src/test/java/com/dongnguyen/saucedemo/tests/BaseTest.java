package com.dongnguyen.saucedemo.tests;

import com.dongnguyen.saucedemo.config.Config;
import com.dongnguyen.saucedemo.driver.DriverFactory;
import com.dongnguyen.saucedemo.pages.LoginPage;
import com.dongnguyen.saucedemo.pages.ProductsPage;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.ByteArrayInputStream;

/** Every test gets a fresh browser, and a failed test attaches a screenshot to the Allure report. */
public abstract class BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        DriverFactory.createDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void stopBrowser(ITestResult result) {
        try {
            if (result.getStatus() == ITestResult.FAILURE) {
                attachScreenshot(result.getName());
            }
        } finally {
            DriverFactory.quitDriver();
        }
    }

    protected WebDriver driver() {
        return DriverFactory.getDriver();
    }

    /** Shortcut for tests whose subject is not the login itself. */
    protected ProductsPage loginAsStandardUser() {
        return new LoginPage(driver())
                .open()
                .loginAs(Config.get("user.standard"), Config.password());
    }

    private void attachScreenshot(String testName) {
        try {
            byte[] png = ((TakesScreenshot) driver()).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Screenshot on failure: " + testName, "image/png",
                    new ByteArrayInputStream(png), ".png");
        } catch (RuntimeException e) {
            // A screenshot must never hide the real test failure.
            System.err.println("Could not take a screenshot: " + e.getMessage());
        }
    }
}
