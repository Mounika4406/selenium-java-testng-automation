
package Tests;

import Base.BaseClass;
import Pages.LoginPage;
import Pages.AddToCartPage;
import Pages.CheckoutPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class CheckoutTest extends BaseClass {

    @Test
    public void verifyCheckout() {

        // Login
        LoginPage login = new LoginPage(driver);

        login.login("standard_user", "secret_sauce");

        // Add product
        AddToCartPage cart = new AddToCartPage(driver);

        cart.addProductToCart();

        // Open cart
        cart.openCart();

        // Checkout
        CheckoutPage checkout =
                new CheckoutPage(driver);

        checkout.completeCheckout(
                "Mounika",
                "QA",
                "533001"
        );

        // Verify order success
        Assert.assertEquals(
                checkout.getSuccessMessage(),
                "Thank you for your order!"
        );
    }
}
