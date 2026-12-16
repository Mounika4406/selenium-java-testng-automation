package Tests;

import Base.BaseClass;
import Pages.*;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class LogoutSessionTest extends BaseClass {

    private void assertLoginPageShown() {

        getWait().until(ExpectedConditions.visibilityOfElementLocated(
                By.id("login-button")));

        Assert.assertTrue(new LoginPage(driver).isLoginPageDisplayed());
    }

    @DataProvider(name = "logoutPages")
    public Object[][] logoutPages() {
        return new Object[][]{
                {"cart"},
                {"detail"},
                {"step-one"},
                {"step-two"}
        };
    }

    // ==========================================
    // LOGOUT
    // ==========================================

    @Test(dataProvider = "loginUsers", dataProviderClass = TestData.class,
            groups = {"regression", "logout"})
    public void logoutForEveryUser(String user) {

        loginAs(user);

        new LogoutPage(driver).logout();

        assertLoginPageShown();

        getWait().until(ExpectedConditions.urlToBe(BASE_URL));
    }

    @Test(dataProvider = "logoutPages", groups = {"regression", "logout"})
    public void logoutFromDifferentPages(String page) {

        loginAs("standard_user");

        AddToCartPage cart = new AddToCartPage(driver);
        ProductsPage products = new ProductsPage(driver);
        CheckoutPage checkout = new CheckoutPage(driver);

        switch (page) {
            case "cart":
                cart.openCart();
                break;
            case "detail":
                products.openProductDetails(TestData.NAMES[0]);
                break;
            case "step-one":
                cart.openCart();
                checkout.clickCheckout();
                break;
            case "step-two":
                cart.addProduct(TestData.SLUGS[0]);
                cart.openCart();
                checkout.clickCheckout();
                checkout.fillInformation("Mounika", "QA", "533001");
                checkout.clickContinue();
                break;
            default:
                throw new IllegalArgumentException("Unknown page: " + page);
        }

        new LogoutPage(driver).logout();

        assertLoginPageShown();
    }

    // ==========================================
    // SESSION BEHAVIOUR AFTER LOGOUT
    // ==========================================

    @Test(groups = {"regression", "logout"})
    public void backButtonAfterLogoutShowsLogin() {

        loginAs("standard_user");

        new LogoutPage(driver).logout();

        driver.navigate().back();

        assertLoginPageShown();
    }

    @Test(groups = {"regression", "logout"})
    public void directAccessAfterLogoutIsBlocked() {

        loginAs("standard_user");

        new LogoutPage(driver).logout();

        driver.get(BASE_URL + "cart.html");

        Assert.assertTrue(new LoginPage(driver).isErrorDisplayed());
    }

    @Test(groups = {"regression", "logout"})
    public void loginFieldsEmptyAfterLogout() {

        loginAs("standard_user");

        new LogoutPage(driver).logout();

        assertLoginPageShown();

        LoginPage login = new LoginPage(driver);

        Assert.assertEquals(login.getEnteredUsername(), "");
        Assert.assertEquals(login.getEnteredPassword(), "");
    }

    @Test(groups = {"regression", "logout"})
    public void loginAgainAfterLogout() {

        loginAs("standard_user");

        new LogoutPage(driver).logout();

        assertLoginPageShown();

        loginAs("standard_user");

        Assert.assertEquals(new ProductsPage(driver).getTitle(), "Products");
    }

    @Test(groups = {"regression", "logout"})
    public void repeatedLoginLogoutCycles() {

        for (int i = 0; i < 3; i++) {

            loginAs("standard_user");

            new LogoutPage(driver).logout();

            assertLoginPageShown();
        }
    }

    @Test(groups = {"regression", "logout"})
    public void switchUserAfterLogout() {

        loginAs("standard_user");

        new LogoutPage(driver).logout();

        assertLoginPageShown();

        loginAs("visual_user");

        Assert.assertEquals(new ProductsPage(driver).getTitle(), "Products");
    }

    @Test(groups = {"regression", "logout"})
    public void menuCloseButtonHidesMenu() {

        loginAs("standard_user");

        ProductsPage products = new ProductsPage(driver);

        products.openMenu();
        products.closeMenu();

        Assert.assertTrue(products.isMenuClosed());
    }
}
