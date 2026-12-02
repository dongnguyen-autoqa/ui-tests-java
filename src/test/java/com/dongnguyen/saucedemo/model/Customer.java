package com.dongnguyen.saucedemo.model;

/** Data entered on the "Checkout: Your Information" step. */
public record Customer(String firstName, String lastName, String postalCode) {

    public static Customer valid() {
        return new Customer("Dong", "Nguyen", "100000");
    }
}
