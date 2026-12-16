
package Tests;

import Base.BaseClass;
import Pages.LoginPage;
import Pages.AddToCartPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AddToCartTest extends BaseClass {

    @Test
    public void verifyAddToCart() {

        // Login
        LoginPage login = new LoginPage(driver);

        login.login("standard_user", "secret_sauce");

        // Add product to cart
        AddToCartPage cart = new AddToCartPage(driver);

        cart.addProductToCart();

        // Verify cart count
        Assert.assertEquals(
                cart.getCartCount(),
                "1"
        );

        // Open cart
        cart.openCart();

        // Verify product name
        Assert.assertEquals(
                cart.getCartProductName(),
                "Sauce Labs Backpack"
        );
    }
}
