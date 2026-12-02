package com.dongnguyen.saucedemo.pages;

import com.dongnguyen.saucedemo.config.Config;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.Duration;

public class LoginPage extends BasePage {

    private static final By USERNAME = dataTest("username");
    private static final By PASSWORD = dataTest("password");
    private static final By LOGIN_BUTTON = dataTest("login-button");
    private static final By ERROR_MESSAGE = dataTest("error");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the login page")
    public LoginPage open() {
        driver.get(Config.baseUrl());
        return waitUntilShown();
    }

    /** Opens a page URL directly, e.g. "/inventory.html", without logging in first. */
    @Step("Open {path} directly")
    public LoginPage openDirectly(String path) {
        driver.get(Config.baseUrl() + path);
        return waitUntilShown();
    }

    public LoginPage waitUntilShown() {
        visible(LOGIN_BUTTON);
        return this;
    }

    @Step("Log in as {username}")
    public ProductsPage loginAs(String username, String password) {
        submit(username, password);
        return new ProductsPage(driver);
    }

    /** For accounts whose login is slow on purpose: waits up to loadTimeout for the products page. */
    @Step("Log in as {username} (slow login)")
    public ProductsPage loginAs(String username, String password, Duration loadTimeout) {
        submit(username, password);
        return new ProductsPage(driver, loadTimeout);
    }

    /** Use for negative cases: stays on the login page so the test can read the error. */
    @Step("Try to log in as '{username}'")
    public LoginPage attemptLogin(String username, String password) {
        submit(username, password);
        return this;
    }

    public String errorMessage() {
        return textOf(ERROR_MESSAGE);
    }

    public boolean isErrorShown() {
        return appears(ERROR_MESSAGE);
    }

    /** True when the login form is shown at the site root (no other page path). */
    public boolean isOnLoginPage() {
        return isDisplayed(LOGIN_BUTTON) && currentPath().isEmpty();
    }

    /** Path after the base URL, e.g. "" on the login page or "/inventory.html". */
    public String currentPath() {
        return driver.getCurrentUrl().replace(Config.baseUrl(), "").replaceAll("^/$", "");
    }

    private void submit(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN_BUTTON);
    }
}
