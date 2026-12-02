package com.dongnguyen.saucedemo.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.math.BigDecimal;
import java.util.List;

/** Step 2 of checkout: "Checkout: Overview" with item total, tax and total. */
public class CheckoutOverviewPage extends BasePage {

    private static final By ITEM_NAMES = dataTest("inventory-item-name");
    private static final By ITEM_PRICES = dataTest("inventory-item-price");
    private static final By SUBTOTAL = dataTest("subtotal-label");
    private static final By TAX = dataTest("tax-label");
    private static final By TOTAL = dataTest("total-label");
    private static final By FINISH = dataTest("finish");

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
        visible(FINISH);
    }

    public List<String> itemNames() {
        return driver.findElements(ITEM_NAMES).stream().map(WebElement::getText).toList();
    }

    public List<BigDecimal> itemPrices() {
        return driver.findElements(ITEM_PRICES).stream().map(e -> Money.parse(e.getText())).toList();
    }

    public BigDecimal itemTotal() {
        return Money.parse(textOf(SUBTOTAL));
    }

    public BigDecimal tax() {
        return Money.parse(textOf(TAX));
    }

    public BigDecimal total() {
        return Money.parse(textOf(TOTAL));
    }

    @Step("Finish the order")
    public CheckoutCompletePage finish() {
        click(FINISH);
        return new CheckoutCompletePage(driver);
    }
}
