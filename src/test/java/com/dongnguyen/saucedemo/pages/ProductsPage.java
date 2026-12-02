package com.dongnguyen.saucedemo.pages;

import com.dongnguyen.saucedemo.model.SortOption;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.math.BigDecimal;
import java.util.List;

public class ProductsPage extends BasePage {

    private static final By TITLE = dataTest("title");
    private static final By INVENTORY_ITEMS = dataTest("inventory-item");
    private static final By ITEM_NAMES = dataTest("inventory-item-name");
    private static final By ITEM_PRICES = dataTest("inventory-item-price");
    private static final By SORT_DROPDOWN = dataTest("product-sort-container");
    private static final By CART_BADGE = dataTest("shopping-cart-badge");
    private static final By CART_LINK = dataTest("shopping-cart-link");

    public ProductsPage(WebDriver driver) {
        super(driver);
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
        visible(ITEM_NAMES);
        return driver.findElements(ITEM_NAMES).stream().map(WebElement::getText).toList();
    }

    public List<BigDecimal> productPrices() {
        visible(ITEM_PRICES);
        return driver.findElements(ITEM_PRICES).stream()
                .map(e -> Money.parse(e.getText()))
                .toList();
    }

    /** Price shown on the products page for one product, e.g. "Sauce Labs Backpack" -> 29.99 */
    public BigDecimal priceOf(String productName) {
        List<String> names = productNames();
        int index = names.indexOf(productName);
        if (index < 0) {
            throw new IllegalArgumentException("Product not on the page: " + productName + ", found " + names);
        }
        return productPrices().get(index);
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

    public boolean isInCart(String productName) {
        return isDisplayed(dataTest("remove-" + slug(productName)));
    }

    /** Number on the cart icon; 0 when the badge is hidden (empty cart). */
    public int cartBadgeCount() {
        return isDisplayed(CART_BADGE) ? Integer.parseInt(textOf(CART_BADGE)) : 0;
    }

    @Step("Open the cart")
    public CartPage openCart() {
        click(CART_LINK);
        return new CartPage(driver);
    }

    /** Sauce Demo builds button ids from the product name: "Sauce Labs Backpack" -> "sauce-labs-backpack" */
    static String slug(String productName) {
        return productName.toLowerCase().trim().replaceAll("[^a-z0-9.()]+", "-");
    }
}
