package com.dongnguyen.saucedemo.pages;

import com.dongnguyen.saucedemo.model.Customer;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Step 1 of checkout: "Checkout: Your Information". */
public class CheckoutInfoPage extends BasePage {

    private static final By FIRST_NAME = dataTest("firstName");
    private static final By LAST_NAME = dataTest("lastName");
    private static final By POSTAL_CODE = dataTest("postalCode");
    private static final By CONTINUE = dataTest("continue");
    private static final By ERROR_MESSAGE = dataTest("error");

    public CheckoutInfoPage(WebDriver driver) {
        super(driver);
        visible(CONTINUE);
    }

    @Step("Enter customer details and continue")
    public CheckoutOverviewPage continueWith(Customer customer) {
        fill(customer);
        return new CheckoutOverviewPage(driver);
    }

    /** Negative cases: stay on this step so the test can read the error. */
    @Step("Try to continue with '{customer}'")
    public CheckoutInfoPage attemptContinue(Customer customer) {
        fill(customer);
        return this;
    }

    public String errorMessage() {
        return textOf(ERROR_MESSAGE);
    }

    public boolean isOnInfoStep() {
        return driver.getCurrentUrl().endsWith("/checkout-step-one.html");
    }

    private void fill(Customer customer) {
        type(FIRST_NAME, customer.firstName());
        type(LAST_NAME, customer.lastName());
        type(POSTAL_CODE, customer.postalCode());
        click(CONTINUE);
    }
}
