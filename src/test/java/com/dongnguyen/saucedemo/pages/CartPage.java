package com.dongnguyen.saucedemo.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class CartPage extends BasePage {

    private static final By TITLE = dataTest("title");
    private static final By ITEM_NAMES = dataTest("inventory-item-name");
    private static final By CHECKOUT = dataTest("checkout");
    private static final By CONTINUE_SHOPPING = dataTest("continue-shopping");

    public CartPage(WebDriver driver) {
        super(driver);
        visible(CHECKOUT);
    }

    public boolean isLoaded() {
        return driver.getCurrentUrl().endsWith("/cart.html") && "Your Cart".equals(textOf(TITLE));
    }

    /** Names of the items in the cart; empty list for an empty cart. */
    public List<String> itemNames() {
        return driver.findElements(ITEM_NAMES).stream().map(WebElement::getText).toList();
    }

    @Step("Remove '{productName}' in the cart")
    public CartPage remove(String productName) {
        click(dataTest("remove-" + ProductsPage.slug(productName)));
        return this;
    }

    @Step("Continue shopping")
    public ProductsPage continueShopping() {
        click(CONTINUE_SHOPPING);
        return new ProductsPage(driver);
    }

    @Step("Go to checkout")
    public CheckoutInfoPage checkout() {
        click(CHECKOUT);
        return new CheckoutInfoPage(driver);
    }
}
