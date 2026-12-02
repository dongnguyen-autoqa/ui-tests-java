package com.dongnguyen.saucedemo.tests;

import com.dongnguyen.saucedemo.pages.CartPage;
import com.dongnguyen.saucedemo.pages.ProductsPage;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Feature("Cart")
public class CartTests extends BaseTest {

    private static final String BACKPACK = "Sauce Labs Backpack";
    private static final String BIKE_LIGHT = "Sauce Labs Bike Light";
    private static final String RED_TSHIRT = "Test.allTheThings() T-Shirt (Red)";

    @Test(groups = {"smoke"}, description = "Added products appear in the cart and on the cart badge")
    public void addedProductsAreInCart() {
        ProductsPage products = loginAsStandardUser()
                .addToCart(BACKPACK)
                .addToCart(BIKE_LIGHT);

        assertEquals(products.waitForCartBadgeCount(2), 2, "Badge should count 2 items");

        CartPage cart = products.openCart();
        assertTrue(cart.isLoaded(), "Cart page should open");
        assertEquals(cart.itemNames(), List.of(BACKPACK, BIKE_LIGHT));
    }

    @Test(description = "A product with special characters in its name can be added")
    public void productWithSpecialCharactersCanBeAdded() {
        ProductsPage products = loginAsStandardUser().addToCart(RED_TSHIRT);

        assertTrue(products.isInCart(RED_TSHIRT), "Button should switch to Remove");
        assertEquals(products.openCart().itemNames(), List.of(RED_TSHIRT));
    }

    @Test(description = "Removing a product on the products page updates the badge")
    public void removeFromProductsPage() {
        ProductsPage products = loginAsStandardUser()
                .addToCart(BACKPACK)
                .addToCart(BIKE_LIGHT)
                .removeFromCart(BACKPACK);

        assertEquals(products.waitForCartBadgeCount(1), 1);
        assertTrue(products.isNotInCart(BACKPACK), "Backpack button should be back to 'Add to cart'");
    }

    @Test(description = "Removing the last item in the cart leaves an empty cart and hides the badge")
    public void removeLastItemInCart() {
        CartPage cart = loginAsStandardUser()
                .addToCart(BACKPACK)
                .openCart()
                .remove(BACKPACK);

        assertTrue(cart.itemNamesOnceCountIs(0).isEmpty(), "Cart should be empty");
        assertEquals(cart.continueShopping().waitForCartBadgeCount(0), 0, "Badge should be hidden");
    }

    @Test(description = "The cart keeps its items after continuing to shop")
    public void cartKeepsItemsAcrossPages() {
        ProductsPage products = loginAsStandardUser()
                .addToCart(BACKPACK)
                .openCart()
                .continueShopping();

        assertTrue(products.isLoaded(), "Continue shopping should return to the products page");
        assertTrue(products.isInCart(BACKPACK), "Backpack should still be in the cart");
        assertEquals(products.waitForCartBadgeCount(1), 1);
    }
}
