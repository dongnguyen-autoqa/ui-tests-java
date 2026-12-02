package com.dongnguyen.saucedemo.pages;

import com.dongnguyen.saucedemo.model.SortOption;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

public class ProductsPage extends BasePage {

    private static final By TITLE = dataTest("title");
    private static final By INVENTORY_ITEMS = dataTest("inventory-item");
    private static final By ITEM_NAME = dataTest("inventory-item-name");
    private static final By ITEM_PRICE = dataTest("inventory-item-price");
    private static final By SORT_DROPDOWN = dataTest("product-sort-container");
    private static final By CART_BADGE = dataTest("shopping-cart-badge");
    private static final By CART_LINK = dataTest("shopping-cart-link");
    private static final By MENU_BUTTON = By.id("react-burger-menu-btn");
    private static final By LOGOUT_LINK = dataTest("logout-sidebar-link");

    /** Waits until the products page is really shown, so no test reads state from the previous page. */
    public ProductsPage(WebDriver driver) {
        this(driver, null);
    }

    /** Same, with a longer wait for a page load that is slow on purpose (performance_glitch_user). */
    public ProductsPage(WebDriver driver, Duration loadTimeout) {
        super(driver);
        WebDriverWait loadWait = loadTimeout == null ? wait : new WebDriverWait(driver, loadTimeout);
        loadWait.until(ExpectedConditions.urlContains("/inventory.html"));
        loadWait.until(ExpectedConditions.visibilityOfElementLocated(SORT_DROPDOWN));
    }

    public boolean isLoaded() {
        return driver.getCurrentUrl().endsWith("/inventory.html") && "Products".equals(textOf(TITLE));
    }

    public int productCount() {
        visible(INVENTORY_ITEMS);
        return driver.findElements(INVENTORY_ITEMS).size();
    }

    @Step("Sort products by {option}")
    public ProductsPage sortBy(SortOption option) {
        new Select(visible(SORT_DROPDOWN)).selectByValue(option.value());
        return this;
    }

    public String selectedSort() {
        return new Select(visible(SORT_DROPDOWN)).getFirstSelectedOption().getText();
    }

    public List<String> productNames() {
        visible(ITEM_NAME);
        return driver.findElements(ITEM_NAME).stream().map(WebElement::getText).toList();
    }

    public List<BigDecimal> productPrices() {
        visible(ITEM_PRICE);
        return driver.findElements(ITEM_PRICE).stream()
                .map(e -> Money.parse(e.getText()))
                .toList();
    }

    /** Price of one product, read inside that product's own card, e.g. "Sauce Labs Backpack" -> 29.99 */
    public BigDecimal priceOf(String productName) {
        visible(INVENTORY_ITEMS);
        return driver.findElements(INVENTORY_ITEMS).stream()
                .filter(card -> card.findElement(ITEM_NAME).getText().equals(productName))
                .findFirst()
                .map(card -> Money.parse(card.findElement(ITEM_PRICE).getText()))
                .orElseThrow(() -> new IllegalArgumentException("Product not on the page: " + productName));
    }

    @Step("Add '{productName}' to the cart")
    public ProductsPage addToCart(String productName) {
        click(dataTest("add-to-cart-" + slug(productName)));
        return this;
    }

    @Step("Remove '{productName}' from the cart")
    public ProductsPage removeFromCart(String productName) {
        click(dataTest("remove-" + slug(productName)));
        return this;
    }

    /** Waits for the product's button to show "Remove"; false if it never does. */
    public boolean isInCart(String productName) {
        return appears(dataTest("remove-" + slug(productName)));
    }

    /** Waits for the product's button to show "Add to cart"; false if it never does. */
    public boolean isNotInCart(String productName) {
        return appears(dataTest("add-to-cart-" + slug(productName)));
    }

    /**
     * Waits up to the timeout for the cart badge to show the expected count (0 = badge hidden),
     * then returns the count actually shown, so a failed assertion reports the real value.
     */
    public int waitForCartBadgeCount(int expected) {
        try {
            if (expected == 0) {
                wait.until(ExpectedConditions.invisibilityOfElementLocated(CART_BADGE));
            } else {
                wait.until(ExpectedConditions.textToBe(CART_BADGE, String.valueOf(expected)));
            }
        } catch (TimeoutException e) {
            // fall through and report what is shown
        }
        try {
            return driver.findElements(CART_BADGE).stream()
                    .filter(WebElement::isDisplayed)
                    .findFirst()
                    .map(badge -> Integer.parseInt(badge.getText()))
                    .orElse(0);
        } catch (StaleElementReferenceException e) {
            return waitForCartBadgeCount(expected); // re-rendered while reading: read again
        }
    }

    @Step("Open the cart")
    public CartPage openCart() {
        click(CART_LINK);
        return new CartPage(driver);
    }

    @Step("Log out")
    public LoginPage logout() {
        click(MENU_BUTTON);
        try {
            click(LOGOUT_LINK);
        } catch (ElementClickInterceptedException e) {
            // The side menu slides in; a click during the animation can hit the overlay. Retry once.
            visible(LOGOUT_LINK);
            click(LOGOUT_LINK);
        }
        return new LoginPage(driver).waitUntilShown();
    }

    /** Sauce Demo builds button ids from the product name: "Sauce Labs Backpack" -> "sauce-labs-backpack" */
    static String slug(String productName) {
        return productName.toLowerCase().trim().replaceAll("[^a-z0-9.()]+", "-");
    }
}
