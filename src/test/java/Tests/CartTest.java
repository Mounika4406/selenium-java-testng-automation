package Tests;

import Base.BaseClass;
import Pages.AddToCartPage;
import Pages.ProductsPage;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Arrays;

public class CartTest extends BaseClass {

    private AddToCartPage openAsStandardUser() {
        loginAs("standard_user");
        return new AddToCartPage(driver);
    }

    // ==========================================
    // PER PRODUCT TESTS (each runs 6 times)
    // ==========================================

    @Test(dataProvider = "products", dataProviderClass = TestData.class,
            groups = {"regression", "cart"})
    public void addSingleProduct(String slug, String name, String price) {

        AddToCartPage cart = openAsStandardUser();

        cart.addProduct(slug);

        Assert.assertEquals(cart.getCartCountAsInt(), 1);

        cart.openCart();

        Assert.assertEquals(cart.getCartItemNames(), Arrays.asList(name));
        Assert.assertEquals(cart.getCartItemPrices(), Arrays.asList("$" + price));
    }

    @Test(dataProvider = "products", dataProviderClass = TestData.class,
            groups = {"regression", "cart"})
    public void removeFromProductsPage(String slug, String name, String price) {

        AddToCartPage cart = openAsStandardUser();

        cart.addProduct(slug);
        cart.removeProduct(slug);

        Assert.assertFalse(cart.isCartBadgeDisplayed());
    }

    @Test(dataProvider = "products", dataProviderClass = TestData.class,
            groups = {"regression", "cart"})
    public void removeFromCartPage(String slug, String name, String price) {

        AddToCartPage cart = openAsStandardUser();

        cart.addProduct(slug);
        cart.openCart();
        cart.removeProduct(slug);

        Assert.assertEquals(cart.getCartItemCount(), 0);
        Assert.assertFalse(cart.isCartBadgeDisplayed());
    }

    @Test(dataProvider = "products", dataProviderClass = TestData.class,
            groups = {"regression", "cart"})
    public void quantityIsOne(String slug, String name, String price) {

        AddToCartPage cart = openAsStandardUser();

        cart.addProduct(slug);
        cart.openCart();

        Assert.assertEquals(cart.getCartQuantities(), Arrays.asList("1"));
    }

    @Test(dataProvider = "products", dataProviderClass = TestData.class,
            groups = {"regression", "cart"})
    public void buttonChangesToRemove(String slug, String name, String price) {

        AddToCartPage cart = openAsStandardUser();

        cart.addProduct(slug);

        Assert.assertEquals(cart.getRemoveButtonText(slug), "Remove");
    }

    @Test(dataProvider = "products", dataProviderClass = TestData.class,
            groups = {"regression", "cart"})
    public void buttonChangesBackToAdd(String slug, String name, String price) {

        AddToCartPage cart = openAsStandardUser();

        cart.addProduct(slug);
        cart.removeProduct(slug);

        Assert.assertEquals(cart.getAddButtonText(slug), "Add to cart");
    }

    // ==========================================
    // MANY PRODUCTS
    // ==========================================

    @Test(dataProvider = "productCounts", dataProviderClass = TestData.class,
            groups = {"regression", "cart"})
    public void addMultipleProducts(int n) {

        AddToCartPage cart = openAsStandardUser();

        TestData.addFirst(cart, n);

        Assert.assertEquals(cart.getCartCountAsInt(), n);

        cart.openCart();

        Assert.assertEquals(cart.getCartItemCount(), n);
        Assert.assertEquals(
                cart.getCartItemNames(),
                Arrays.asList(Arrays.copyOfRange(TestData.NAMES, 0, n)));
    }

    @Test(dataProvider = "productCountsFromTwo", dataProviderClass = TestData.class,
            groups = {"regression", "cart"})
    public void removeOneOfMany(int n) {

        AddToCartPage cart = openAsStandardUser();

        TestData.addFirst(cart, n);
        cart.removeProduct(TestData.SLUGS[0]);

        Assert.assertEquals(cart.getCartCountAsInt(), n - 1);
    }

    // ==========================================
    // CART PAGE AND NAVIGATION
    // ==========================================

    @Test(groups = {"regression", "cart"})
    public void badgeHiddenWhenCartEmpty() {

        AddToCartPage cart = openAsStandardUser();

        Assert.assertFalse(cart.isCartBadgeDisplayed());
    }

    @Test(groups = {"regression", "cart"})
    public void emptyCartShowsNoItems() {

        AddToCartPage cart = openAsStandardUser();

        cart.openCart();

        Assert.assertEquals(cart.getCartItemCount(), 0);
    }

    @Test(groups = {"regression", "cart"})
    public void cartIconOpensCartPage() {

        AddToCartPage cart = openAsStandardUser();

        cart.openCart();

        getWait().until(ExpectedConditions.urlContains("cart.html"));

        Assert.assertTrue(driver.getCurrentUrl().contains("cart.html"));
    }

    @Test(groups = {"regression", "cart"})
    public void cartPageTitle() {

        AddToCartPage cart = openAsStandardUser();

        cart.openCart();

        Assert.assertEquals(cart.getPageTitle(), "Your Cart");
    }

    @Test(groups = {"regression", "cart"})
    public void cartColumnLabels() {

        AddToCartPage cart = openAsStandardUser();

        cart.openCart();
        cart.getCartItemCount();   // waits for cart page

        Assert.assertEquals(cart.getQuantityLabel(), "QTY");
        Assert.assertEquals(cart.getDescriptionLabel(), "Description");
    }

    @Test(groups = {"regression", "cart"})
    public void continueShoppingReturnsToProducts() {

        AddToCartPage cart = openAsStandardUser();

        cart.openCart();
        cart.clickContinueShopping();

        getWait().until(ExpectedConditions.urlContains("inventory.html"));

        Assert.assertTrue(driver.getCurrentUrl().contains("inventory.html"));
    }

    @Test(groups = {"regression", "cart"})
    public void cartKeepsItemsAfterRefresh() {

        AddToCartPage cart = openAsStandardUser();

        cart.addProduct(TestData.SLUGS[0]);
        cart.refreshPage();

        getWait().until(ExpectedConditions.visibilityOfElementLocated(
                By.className("shopping_cart_badge")));

        Assert.assertEquals(cart.getCartCountAsInt(), 1);
    }

    @Test(groups = {"regression", "cart"})
    public void cartKeepsItemsAfterNavigation() {

        AddToCartPage cart = openAsStandardUser();

        cart.addProduct(TestData.SLUGS[0]);
        cart.openCart();
        cart.clickContinueShopping();

        Assert.assertEquals(cart.getCartCountAsInt(), 1);
    }

    @Test(groups = {"regression", "cart"})
    public void resetAppStateClearsCart() {

        AddToCartPage cart = openAsStandardUser();
        ProductsPage products = new ProductsPage(driver);

        TestData.addFirst(cart, 2);

        products.openMenu();
        products.clickResetAppState();

        Assert.assertFalse(cart.isCartBadgeDisplayed());
    }
}
