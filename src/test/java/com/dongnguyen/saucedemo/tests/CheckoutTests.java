package com.dongnguyen.saucedemo.tests;

import com.dongnguyen.saucedemo.model.Customer;
import com.dongnguyen.saucedemo.pages.CheckoutCompletePage;
import com.dongnguyen.saucedemo.pages.CheckoutInfoPage;
import com.dongnguyen.saucedemo.pages.CheckoutOverviewPage;
import com.dongnguyen.saucedemo.pages.ProductsPage;
import io.qameta.allure.Feature;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Feature("Checkout")
public class CheckoutTests extends BaseTest {

    private static final String BACKPACK = "Sauce Labs Backpack";
    private static final String FLEECE_JACKET = "Sauce Labs Fleece Jacket";
    private static final BigDecimal TAX_RATE = new BigDecimal("0.08");

    @Test(groups = {"smoke"}, description = "A customer completes an order end to end")
    public void completeOrder() {
        CheckoutCompletePage complete = loginAsStandardUser()
                .addToCart(BACKPACK)
                .openCart()
                .checkout()
                .continueWith(Customer.valid())
                .finish();

        assertTrue(complete.isOnCompletePage(), "Order confirmation page should open");
        assertEquals(complete.header(), "Thank you for your order!");
        assertTrue(complete.isCartEmpty(), "Cart should be empty after the order");
    }

    @Test(description = "Overview totals: item total = sum of prices, tax = 8%, total = item total + tax")
    public void overviewTotalsAreCorrect() {
        ProductsPage products = loginAsStandardUser();
        BigDecimal backpackPrice = products.priceOf(BACKPACK);
        BigDecimal jacketPrice = products.priceOf(FLEECE_JACKET);

        CheckoutOverviewPage overview = products
                .addToCart(BACKPACK)
                .addToCart(FLEECE_JACKET)
                .openCart()
                .checkout()
                .continueWith(Customer.valid());

        assertEquals(overview.itemNames(), List.of(BACKPACK, FLEECE_JACKET));
        assertEquals(overview.itemPrices(), List.of(backpackPrice, jacketPrice),
                "Overview prices should match the products page");

        BigDecimal expectedItemTotal = backpackPrice.add(jacketPrice);
        BigDecimal expectedTax = expectedItemTotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);

        assertEquals(overview.itemTotal(), expectedItemTotal, "Item total");
        assertEquals(overview.tax(), expectedTax, "Tax (8%)");
        assertEquals(overview.total(), expectedItemTotal.add(expectedTax), "Total");
    }

    @DataProvider(name = "missingInfo", parallel = true)
    public Object[][] missingInfo() {
        return new Object[][]{
                {new Customer("", "Nguyen", "100000"), "Error: First Name is required"},
                {new Customer("Dong", "", "100000"), "Error: Last Name is required"},
                {new Customer("Dong", "Nguyen", ""), "Error: Postal Code is required"},
        };
    }

    @Test(dataProvider = "missingInfo", description = "Each required field blocks checkout with its own error")
    public void missingCustomerInfoShowsError(Customer customer, String expectedError) {
        CheckoutInfoPage info = loginAsStandardUser()
                .addToCart(BACKPACK)
                .openCart()
                .checkout()
                .attemptContinue(customer);

        assertEquals(info.errorMessage(), expectedError);
        assertTrue(info.isOnInfoStep(), "Customer should stay on the information step");
    }
}
