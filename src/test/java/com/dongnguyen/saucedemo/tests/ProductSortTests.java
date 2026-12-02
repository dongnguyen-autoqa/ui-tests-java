package com.dongnguyen.saucedemo.tests;

import com.dongnguyen.saucedemo.model.SortOption;
import com.dongnguyen.saucedemo.pages.ProductsPage;
import io.qameta.allure.Feature;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import static org.testng.Assert.assertEquals;

@Feature("Product sorting")
public class ProductSortTests extends BaseTest {

    @Test(description = "Products are sorted by name A to Z by default")
    public void defaultSortIsNameAToZ() {
        ProductsPage products = loginAsStandardUser();

        assertEquals(products.selectedSort(), SortOption.NAME_A_TO_Z.label());
        List<String> names = products.productNames();
        assertEquals(names, sorted(names, Comparator.naturalOrder()), "Default order should be A to Z");
    }

    @DataProvider(name = "nameSorts", parallel = true)
    public Object[][] nameSorts() {
        return new Object[][]{
                {SortOption.NAME_A_TO_Z, Comparator.<String>naturalOrder()},
                {SortOption.NAME_Z_TO_A, Comparator.<String>reverseOrder()},
        };
    }

    @Test(dataProvider = "nameSorts", description = "Sorting by name orders the product names")
    public void sortByName(SortOption option, Comparator<String> expectedOrder) {
        ProductsPage products = loginAsStandardUser().sortBy(option);

        // The oracle is computed from the page data, not hard-coded, so new products do not break the test.
        List<String> names = products.productNames();
        assertEquals(names, sorted(names, expectedOrder), "Names should follow " + option.label());
        assertEquals(products.selectedSort(), option.label());
    }

    @DataProvider(name = "priceSorts", parallel = true)
    public Object[][] priceSorts() {
        return new Object[][]{
                {SortOption.PRICE_LOW_TO_HIGH, Comparator.<BigDecimal>naturalOrder()},
                {SortOption.PRICE_HIGH_TO_LOW, Comparator.<BigDecimal>reverseOrder()},
        };
    }

    @Test(dataProvider = "priceSorts", description = "Sorting by price orders the product prices")
    public void sortByPrice(SortOption option, Comparator<BigDecimal> expectedOrder) {
        ProductsPage products = loginAsStandardUser().sortBy(option);

        List<BigDecimal> prices = products.productPrices();
        assertEquals(prices, sorted(prices, expectedOrder), "Prices should follow " + option.label());
        assertEquals(products.selectedSort(), option.label());
    }

    private static <T> List<T> sorted(List<T> values, Comparator<T> order) {
        return values.stream().sorted(order).toList();
    }
}
