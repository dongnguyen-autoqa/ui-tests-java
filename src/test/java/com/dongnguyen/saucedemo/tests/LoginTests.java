package com.dongnguyen.saucedemo.tests;

import com.dongnguyen.saucedemo.config.Config;
import com.dongnguyen.saucedemo.pages.LoginPage;
import com.dongnguyen.saucedemo.pages.ProductsPage;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Feature("Login")
public class LoginTests extends BaseTest {

    @Test(groups = {"smoke"}, description = "Standard user logs in and lands on the products page")
    public void standardUserCanLogIn() {
        ProductsPage products = new LoginPage(driver())
                .open()
                .loginAs(Config.get("user.standard"), Config.password());

        assertTrue(products.isLoaded(), "Products page should be shown after a valid login");
        assertEquals(products.productCount(), 6, "Catalogue should list 6 products");
    }

    /**
     * Negative cases as a table: username, password, expected error.
     * Covers the equivalence classes empty username, empty password, wrong password,
     * unknown user and a locked account.
     */
    @DataProvider(name = "invalidLogins", parallel = true)
    public Object[][] invalidLogins() {
        String password = Config.password();
        return new Object[][]{
                {"", password, "Epic sadface: Username is required"},
                {Config.get("user.standard"), "", "Epic sadface: Password is required"},
                {Config.get("user.standard"), "wrong_password",
                        "Epic sadface: Username and password do not match any user in this service"},
                {"unknown_user", password,
                        "Epic sadface: Username and password do not match any user in this service"},
                {Config.get("user.locked"), password, "Epic sadface: Sorry, this user has been locked out."},
        };
    }

    @Test(dataProvider = "invalidLogins", description = "Invalid login shows the matching error and stays on the login page")
    @Description("Each row is one invalid input class; the user must stay on the login page with a clear error.")
    public void invalidLoginShowsError(String username, String password, String expectedError) {
        LoginPage login = new LoginPage(driver())
                .open()
                .attemptLogin(username, password);

        assertTrue(login.isErrorShown(), "An error message should be shown");
        assertEquals(login.errorMessage(), expectedError);
        assertTrue(driver().getCurrentUrl().replaceAll("/$", "").equals(Config.baseUrl()),
                "User should stay on the login page");
    }
}
