package Tests;

import Base.BaseClass;
import Pages.AddToCartPage;
import Pages.ProductsPage;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ProductsTest extends BaseClass {

    private ProductsPage openAs(String user) {
        loginAs(user);
        return new ProductsPage(driver);
    }

    // ==========================================
    // DATA PROVIDERS
    // ==========================================

    // user, sort option -> 8 rows
    @DataProvider(name = "sortCases")
    public Object[][] sortCases() {
        return new Object[][]{
                {"standard_user", "az"},
                {"standard_user", "za"},
                {"standard_user", "lohi"},
                {"standard_user", "hilo"},
                {"performance_glitch_user", "az"},
                {"performance_glitch_user", "za"},
                {"performance_glitch_user", "lohi"},
                {"performance_glitch_user", "hilo"}
        };
    }

    @DataProvider(name = "socialNetworks")
    public Object[][] socialNetworks() {
        return new Object[][]{{"twitter"}, {"facebook"}, {"linkedin"}};
    }

    // ==========================================
    // PER PRODUCT TESTS (each runs 6 times)
    // ==========================================

    @Test(dataProvider = "products", dataProviderClass = TestData.class,
            groups = {"regression", "products"})
    public void productNameIsDisplayed(String slug, String name, String price) {

        ProductsPage products = openAs("standard_user");

        Assert.assertTrue(products.getProductNames().contains(name));
    }

    @Test(dataProvider = "products", dataProviderClass = TestData.class,
            groups = {"regression", "products"})
    public void productPriceIsCorrect(String slug, String name, String price) {

        ProductsPage products = openAs("standard_user");

        Assert.assertEquals(products.getPrice(name), "$" + price);
    }

    @Test(dataProvider = "products", dataProviderClass = TestData.class,
            groups = {"regression", "products"})
    public void productImageIsLoaded(String slug, String name, String price) {

        ProductsPage products = openAs("standard_user");

        Assert.assertTrue(products.isImageLoaded(name), "Image should load");
    }

    @Test(dataProvider = "products", dataProviderClass = TestData.class,
            groups = {"regression", "products"})
    public void productDescriptionIsDisplayed(String slug, String name, String price) {

        ProductsPage products = openAs("standard_user");

        Assert.assertFalse(products.getDescription(name).trim().isEmpty());
    }

    @Test(dataProvider = "products", dataProviderClass = TestData.class,
            groups = {"regression", "products"})
    public void addToCartButtonLabel(String slug, String name, String price) {

        ProductsPage products = openAs("standard_user");

        Assert.assertEquals(products.getAddButtonText(name), "Add to cart");
    }

    @Test(dataProvider = "products", dataProviderClass = TestData.class,
            groups = {"regression", "products"})
    public void clickingNameOpensDetailPage(String slug, String name, String price) {

        ProductsPage products = openAs("standard_user");

        products.openProductDetails(name);

        Assert.assertEquals(products.getDetailName(), name);
    }

    @Test(dataProvider = "products", dataProviderClass = TestData.class,
            groups = {"regression", "products"})
    public void detailPagePriceMatches(String slug, String name, String price) {

        ProductsPage products = openAs("standard_user");

        products.openProductDetails(name);

        Assert.assertEquals(products.getDetailPrice(), "$" + price);
    }

    @Test(dataProvider = "products", dataProviderClass = TestData.class,
            groups = {"regression", "products"})
    public void detailPageBackButton(String slug, String name, String price) {

        ProductsPage products = openAs("standard_user");

        products.openProductDetails(name);
        products.clickDetailBack();

        Assert.assertEquals(products.getTitle(), "Products");
    }

    @Test(dataProvider = "products", dataProviderClass = TestData.class,
            groups = {"regression", "products"})
    public void addFromDetailPage(String slug, String name, String price) {

        ProductsPage products = openAs("standard_user");
        AddToCartPage cart = new AddToCartPage(driver);

        products.openProductDetails(name);
        products.clickDetailAdd();

        Assert.assertEquals(cart.getCartCountAsInt(), 1);
    }

    @Test(dataProvider = "products", dataProviderClass = TestData.class,
            groups = {"regression", "products"})
    public void removeFromDetailPage(String slug, String name, String price) {

        ProductsPage products = openAs("standard_user");
        AddToCartPage cart = new AddToCartPage(driver);

        products.openProductDetails(name);
        products.clickDetailAdd();
        products.clickDetailRemove();

        Assert.assertFalse(cart.isCartBadgeDisplayed());
    }

    // ==========================================
    // PAGE LEVEL TESTS
    // ==========================================

    @Test(groups = {"regression", "products"})
    public void productsPageTitle() {

        Assert.assertEquals(openAs("standard_user").getTitle(), "Products");
    }

    @Test(groups = {"regression", "products"})
    public void sixProductsDisplayed() {

        Assert.assertEquals(openAs("standard_user").getProductCount(), 6);
    }

    @Test(groups = {"regression", "products"})
    public void browserTabTitleOnProductsPage() {

        openAs("standard_user");

        Assert.assertEquals(driver.getTitle(), "Swag Labs");
    }

    @Test(groups = {"regression", "products"})
    public void defaultSortIsAtoZ() {

        ProductsPage products = openAs("standard_user");

        List<String> actual = products.getProductNames();
        List<String> expected = new ArrayList<>(actual);
        Collections.sort(expected);

        Assert.assertEquals(actual, expected);
    }

    // ==========================================
    // SORTING
    // ==========================================

    @Test(dataProvider = "sortCases", groups = {"regression", "sorting"})
    public void sortingWorks(String user, String option) {

        ProductsPage products = openAs(user);

        products.sortBy(option);

        if (option.equals("az") || option.equals("za")) {

            List<String> actual = products.getProductNames();
            List<String> expected = new ArrayList<>(actual);
            Collections.sort(expected);
            if (option.equals("za")) {
                Collections.reverse(expected);
            }
            Assert.assertEquals(actual, expected);

        } else {

            List<Double> actual = products.getProductPrices();
            List<Double> expected = new ArrayList<>(actual);
            Collections.sort(expected);
            if (option.equals("hilo")) {
                Collections.reverse(expected);
            }
            Assert.assertEquals(actual, expected);
        }
    }

    // ==========================================
    // FOOTER + SIDE MENU
    // ==========================================

    @Test(dataProvider = "socialNetworks", groups = {"regression", "products"})
    public void socialLinksPresent(String network) {

        ProductsPage products = openAs("standard_user");

        Assert.assertTrue(products.isSocialLinkDisplayed(network));
        Assert.assertTrue(products.getSocialLinkHref(network).contains("saucelabs"));
    }

    @Test(groups = {"regression", "products"})
    public void menuHasFourOptions() {

        ProductsPage products = openAs("standard_user");

        products.openMenu();

        Assert.assertEquals(products.getMenuItemCount(), 4);
    }

    @Test(groups = {"regression", "products"})
    public void aboutLinkOpensSauceLabs() {

        ProductsPage products = openAs("standard_user");

        products.openMenu();
        products.clickAbout();

        getWait().until(ExpectedConditions.urlContains("saucelabs.com"));

        Assert.assertTrue(driver.getCurrentUrl().contains("saucelabs.com"));
    }

    @Test(groups = {"regression", "products"})
    public void allItemsLinkReturnsToProducts() {

        ProductsPage products = openAs("standard_user");

        products.openProductDetails(TestData.NAMES[0]);
        products.openMenu();
        products.clickAllItems();

        getWait().until(ExpectedConditions.urlContains("inventory.html"));

        Assert.assertEquals(products.getTitle(), "Products");
    }
}
