package Tests;

import Base.BaseClass;
import Pages.AddToCartPage;
import Pages.CheckoutPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class UserFlowTest extends BaseClass {

    // 3 users x 6 products = 18 full end-to-end purchases
    @Test(dataProvider = "userAndProduct", dataProviderClass = TestData.class,
            groups = {"regression", "e2e"},
            description = "Full purchase flow for each user and product")
    public void fullPurchaseFlow(String user, String slug, String name, String price) {

        loginAs(user);

        AddToCartPage cart = new AddToCartPage(driver);
        cart.addProduct(slug);

        Assert.assertEquals(cart.getCartCountAsInt(), 1);

        cart.openCart();

        Assert.assertEquals(cart.getCartItemNames().get(0), name);

        CheckoutPage checkout = new CheckoutPage(driver);
        checkout.completeCheckout("Mounika", "QA", "533001");

        Assert.assertEquals(
                checkout.getSuccessMessage(),
                "Thank you for your order!"
        );
    }
}
