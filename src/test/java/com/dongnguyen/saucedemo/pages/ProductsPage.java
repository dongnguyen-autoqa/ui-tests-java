package com.dongnguyen.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProductsPage extends BasePage {

    private static final By TITLE = dataTest("title");
    private static final By INVENTORY_ITEMS = dataTest("inventory-item");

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
}
