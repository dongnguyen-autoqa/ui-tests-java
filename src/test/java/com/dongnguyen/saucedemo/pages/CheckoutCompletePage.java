package com.dongnguyen.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Last step: "Checkout: Complete!" */
public class CheckoutCompletePage extends BasePage {

    private static final By COMPLETE_HEADER = dataTest("complete-header");
    private static final By BACK_HOME = dataTest("back-to-products");
    private static final By CART_BADGE = dataTest("shopping-cart-badge");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
        visible(BACK_HOME);
    }

    public boolean isOnCompletePage() {
        return driver.getCurrentUrl().endsWith("/checkout-complete.html");
    }

    public String header() {
        return textOf(COMPLETE_HEADER);
    }

    public boolean isCartEmpty() {
        return !isDisplayed(CART_BADGE);
    }
}
