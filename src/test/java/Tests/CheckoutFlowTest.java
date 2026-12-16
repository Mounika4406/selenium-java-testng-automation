package Tests;

import Base.BaseClass;
import Pages.AddToCartPage;
import Pages.CheckoutPage;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Arrays;

public class CheckoutFlowTest extends BaseClass {

    // ==========================================
    // HELPERS
    // ==========================================

    // login -> add the given products -> open cart -> click Checkout
    private CheckoutPage startCheckout(String... slugs) {

        loginAs("standard_user");

        AddToCartPage cart = new AddToCartPage(driver);

        for (String slug : slugs) {
            cart.addProduct(slug);
        }

        cart.openCart();

        CheckoutPage checkout = new CheckoutPage(driver);
        checkout.clickCheckout();

        return checkout;
    }

    // same, but adds the first n products
    private CheckoutPage startCheckoutWithFirst(int n) {
        return startCheckout(Arrays.copyOfRange(TestData.SLUGS, 0, n));
    }

    // fill form + continue -> now on the overview page
    private void goToOverview(CheckoutPage checkout) {
        checkout.fillInformation("Mounika", "QA", "533001");
        checkout.clickContinue();
    }

    // ==========================================
    // DATA PROVIDERS
    // ==========================================

    // first, last, postal, expected error  -> 7 rows
    @DataProvider(name = "checkoutNegative")
    public Object[][] checkoutNegative() {
        return new Object[][]{
                {"", "", "", "Error: First Name is required"},
                {"", "QA", "533001", "Error: First Name is required"},
                {"", "", "533001", "Error: First Name is required"},
                {"", "QA", "", "Error: First Name is required"},
                {"Mounika", "", "", "Error: Last Name is required"},
                {"Mounika", "", "533001", "Error: Last Name is required"},
                {"Mounika", "QA", "", "Error: Postal Code is required"}
        };
    }

    // first, last, postal -> 7 rows (all should be accepted)
    @DataProvider(name = "checkoutPositive")
    public Object[][] checkoutPositive() {
        return new Object[][]{
                {"Mounika", "QA", "533001"},
                {"A", "B", "1"},
                {"a".repeat(100), "b".repeat(100), "1".repeat(20)},
                {"O'Brien", "Smith-Jones", "SW1A 1AA"},
                {"123", "456", "789"},
                {"Jos\u00e9", "Mu\u00f1oz", "28001"},
                {"<b>x</b>", "<i>y</i>", "12345"}
        };
    }

    // field id, placeholder
    @DataProvider(name = "checkoutFields")
    public Object[][] checkoutFields() {
        return new Object[][]{
                {"first-name", "First Name"},
                {"last-name", "Last Name"},
                {"postal-code", "Zip/Postal Code"}
        };
    }

    // ==========================================
    // STEP ONE : INFORMATION FORM
    // ==========================================

    @Test(dataProvider = "checkoutNegative", groups = {"regression", "checkout"})
    public void checkoutFormValidation(
            String first, String last, String postal, String expectedError) {

        CheckoutPage checkout = startCheckout(TestData.SLUGS[0]);

        checkout.fillInformation(first, last, postal);
        checkout.clickContinue();

        Assert.assertEquals(checkout.getErrorMessage(), expectedError);
    }

    @Test(dataProvider = "checkoutPositive", groups = {"regression", "checkout"})
    public void checkoutFormAcceptsData(String first, String last, String postal) {

        CheckoutPage checkout = startCheckout(TestData.SLUGS[0]);

        checkout.fillInformation(first, last, postal);
        checkout.clickContinue();

        Assert.assertEquals(checkout.getPageTitle(), "Checkout: Overview");
    }

    @Test(dataProvider = "checkoutFields", groups = {"regression", "checkout"})
    public void checkoutFieldsAndPlaceholders(String fieldId, String placeholder) {

        CheckoutPage checkout = startCheckout(TestData.SLUGS[0]);

        Assert.assertTrue(checkout.isFieldDisplayed(fieldId));
        Assert.assertEquals(checkout.getPlaceholder(fieldId), placeholder);
    }

    @Test(groups = {"regression", "checkout"})
    public void stepOnePageTitle() {

        CheckoutPage checkout = startCheckout(TestData.SLUGS[0]);

        Assert.assertEquals(checkout.getPageTitle(), "Checkout: Your Information");
    }

    @Test(groups = {"regression", "checkout"})
    public void stepOneCancelReturnsToCart() {

        CheckoutPage checkout = startCheckout(TestData.SLUGS[0]);

        checkout.clickCancel();

        getWait().until(ExpectedConditions.urlContains("cart.html"));

        Assert.assertTrue(driver.getCurrentUrl().contains("cart.html"));
    }

    @Test(groups = {"regression", "checkout"})
    public void closeCheckoutErrorMessage() {

        CheckoutPage checkout = startCheckout(TestData.SLUGS[0]);

        checkout.clickContinue();

        Assert.assertTrue(checkout.isErrorPresent(), "Error should show");

        checkout.closeError();

        Assert.assertFalse(checkout.isErrorPresent(), "Error should close");
    }

    // ==========================================
    // STEP TWO : OVERVIEW
    // ==========================================

    @Test(dataProvider = "products", dataProviderClass = TestData.class,
            groups = {"regression", "checkout"})
    public void overviewShowsSelectedProduct(String slug, String name, String price) {

        CheckoutPage checkout = startCheckout(slug);

        goToOverview(checkout);

        Assert.assertEquals(checkout.getOverviewItemNames(), Arrays.asList(name));
        Assert.assertEquals(checkout.getOverviewItemPrices(), Arrays.asList("$" + price));
    }

    @Test(dataProvider = "products", dataProviderClass = TestData.class,
            groups = {"regression", "checkout"})
    public void overviewTotalsSingleProduct(String slug, String name, String price) {

        CheckoutPage checkout = startCheckout(slug);

        goToOverview(checkout);

        double subtotal = Double.parseDouble(price);

        Assert.assertEquals(checkout.getSubtotal(), subtotal, 0.001);
        Assert.assertEquals(checkout.getTax(), TestData.taxOf(subtotal), 0.001);
        Assert.assertEquals(checkout.getTotal(), TestData.totalOf(subtotal), 0.001);
    }

    @Test(dataProvider = "productCountsFromTwo", dataProviderClass = TestData.class,
            groups = {"regression", "checkout"})
    public void overviewTotalsMultipleProducts(int n) {

        CheckoutPage checkout = startCheckoutWithFirst(n);

        goToOverview(checkout);

        double subtotal = TestData.subtotalOfFirst(n);

        Assert.assertEquals(checkout.getSubtotal(), subtotal, 0.001);
        Assert.assertEquals(checkout.getTax(), TestData.taxOf(subtotal), 0.001);
        Assert.assertEquals(checkout.getTotal(), TestData.totalOf(subtotal), 0.001);
    }

    @Test(groups = {"regression", "checkout"})
    public void overviewPaymentInformation() {

        CheckoutPage checkout = startCheckout(TestData.SLUGS[0]);

        goToOverview(checkout);

        Assert.assertEquals(checkout.getPaymentInfo(), "SauceCard #31337");
    }

    @Test(groups = {"regression", "checkout"})
    public void overviewShippingInformation() {

        CheckoutPage checkout = startCheckout(TestData.SLUGS[0]);

        goToOverview(checkout);

        Assert.assertEquals(checkout.getShippingInfo(), "Free Pony Express Delivery!");
    }

    @Test(groups = {"regression", "checkout"})
    public void overviewCancelReturnsToProducts() {

        CheckoutPage checkout = startCheckout(TestData.SLUGS[0]);

        goToOverview(checkout);
        checkout.clickCancel();

        getWait().until(ExpectedConditions.urlContains("inventory.html"));

        Assert.assertTrue(driver.getCurrentUrl().contains("inventory.html"));
    }

    // ==========================================
    // FINISH : PLACE THE ORDER
    // ==========================================

    @Test(dataProvider = "products", dataProviderClass = TestData.class,
            groups = {"smoke", "regression", "checkout"})
    public void purchaseSingleProduct(String slug, String name, String price) {

        CheckoutPage checkout = startCheckout(slug);

        goToOverview(checkout);
        checkout.clickFinish();

        Assert.assertEquals(checkout.getSuccessMessage(), "Thank you for your order!");
    }

    @Test(dataProvider = "productCounts", dataProviderClass = TestData.class,
            groups = {"regression", "checkout"})
    public void purchaseMultipleProducts(int n) {

        CheckoutPage checkout = startCheckoutWithFirst(n);

        goToOverview(checkout);
        checkout.clickFinish();

        Assert.assertEquals(checkout.getSuccessMessage(), "Thank you for your order!");
    }

    @Test(groups = {"regression", "checkout"})
    public void completePageTitle() {

        CheckoutPage checkout = startCheckout(TestData.SLUGS[0]);

        goToOverview(checkout);
        checkout.clickFinish();

        Assert.assertEquals(checkout.getPageTitle(), "Checkout: Complete!");
    }

    @Test(groups = {"regression", "checkout"})
    public void completePageText() {

        CheckoutPage checkout = startCheckout(TestData.SLUGS[0]);

        goToOverview(checkout);
        checkout.clickFinish();

        Assert.assertTrue(checkout.getCompleteText().contains("Your order has been dispatched"));
    }

    @Test(groups = {"regression", "checkout"})
    public void backHomeAfterOrder() {

        CheckoutPage checkout = startCheckout(TestData.SLUGS[0]);

        goToOverview(checkout);
        checkout.clickFinish();
        checkout.clickBackHome();

        getWait().until(ExpectedConditions.urlContains("inventory.html"));

        Assert.assertTrue(driver.getCurrentUrl().contains("inventory.html"));
    }

    @Test(groups = {"regression", "checkout"})
    public void cartIsEmptyAfterOrder() {

        CheckoutPage checkout = startCheckout(TestData.SLUGS[0]);

        goToOverview(checkout);
        checkout.clickFinish();
        checkout.clickBackHome();

        Assert.assertFalse(new AddToCartPage(driver).isCartBadgeDisplayed());
    }
}
