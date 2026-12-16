package Tests;

import Base.BaseClass;
import Pages.LoginPage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class LoginAdvancedTest extends BaseClass {

    private static final String MISMATCH =
            "Epic sadface: Username and password do not match any user in this service";

    // ==========================================
    // DATA PROVIDERS
    // ==========================================

    @DataProvider(name = "advancedInvalidLogin")
    public Object[][] advancedInvalidLogin() {

        String longText = "a".repeat(200);

        return new Object[][]{
                // wrong case
                {"STANDARD_USER", "secret_sauce", MISMATCH},
                {"standard_user", "SECRET_SAUCE", MISMATCH},
                // extra spaces
                {" standard_user", "secret_sauce", MISMATCH},
                {"standard_user ", "secret_sauce", MISMATCH},
                {"standard_user", " secret_sauce", MISMATCH},
                {"   ", "secret_sauce", MISMATCH},
                {"standard_user", "   ", MISMATCH},
                // injection style input
                {"' OR '1'='1", "secret_sauce", MISMATCH},
                {"standard_user", "' OR '1'='1", MISMATCH},
                {"admin' --", "x", MISMATCH},
                {"<script>alert(1)</script>", "secret_sauce", MISMATCH},
                {"standard_user<script>", "secret_sauce", MISMATCH},
                // very long input
                {longText, "secret_sauce", MISMATCH},
                {"standard_user", longText, MISMATCH},
                // numbers and symbols
                {"12345", "12345", MISMATCH},
                {"!@#$%^&*()", "!@#$%^&*()", MISMATCH},
                // right user, wrong password
                {"locked_out_user", "wrong_password", MISMATCH},
                {"problem_user", "wrong_password", MISMATCH},
                {"performance_glitch_user", "wrong_password", MISMATCH},
                {"error_user", "wrong_password", MISMATCH},
                // required field messages
                {"visual_user", "", "Epic sadface: Password is required"},
                {"locked_out_user", "", "Epic sadface: Password is required"},
                {"", "wrong_password", "Epic sadface: Username is required"}
        };
    }

    @DataProvider(name = "protectedPages")
    public Object[][] protectedPages() {
        return new Object[][]{
                {"inventory.html"},
                {"cart.html"},
                {"checkout-step-one.html"},
                {"checkout-step-two.html"},
                {"checkout-complete.html"},
                {"inventory-item.html?id=1"}
        };
    }

    // ==========================================
    // NEGATIVE LOGIN
    // ==========================================

    @Test(dataProvider = "advancedInvalidLogin",
            groups = {"regression", "login"},
            description = "Invalid / edge-case login inputs")
    public void invalidLoginAdvanced(String user, String pass, String expected) {

        LoginPage login = new LoginPage(driver);

        login.login(user, pass);

        Assert.assertTrue(login.isErrorDisplayed(), "Error should be displayed");

        Assert.assertEquals(login.getErrorMessage(), expected);
    }

    // ==========================================
    // OPEN PAGES WITHOUT LOGIN
    // ==========================================

    @Test(dataProvider = "protectedPages",
            groups = {"regression", "login"},
            description = "Opening a protected page without login is blocked")
    public void directAccessWithoutLogin(String page) {

        driver.get(BASE_URL + page);

        LoginPage login = new LoginPage(driver);

        Assert.assertTrue(login.isErrorDisplayed(), "Error should be displayed");

        String path = "/" + page.split("\\?")[0];

        Assert.assertEquals(
                login.getErrorMessage(),
                "Epic sadface: You can only access '" + path + "' when you are logged in."
        );
    }

    // ==========================================
    // LOGIN PAGE UI
    // ==========================================

    @Test(groups = {"regression", "login"})
    public void usernamePlaceholderTest() {
        Assert.assertEquals(
                driver.findElement(By.id("user-name")).getAttribute("placeholder"),
                "Username");
    }

    @Test(groups = {"regression", "login"})
    public void passwordPlaceholderTest() {
        Assert.assertEquals(
                driver.findElement(By.id("password")).getAttribute("placeholder"),
                "Password");
    }

    @Test(groups = {"regression", "login"})
    public void loginButtonLabelTest() {
        Assert.assertEquals(
                driver.findElement(By.id("login-button")).getAttribute("value"),
                "Login");
    }

    @Test(groups = {"regression", "login"})
    public void loginLogoTextTest() {
        Assert.assertEquals(
                driver.findElement(By.className("login_logo")).getText(),
                "Swag Labs");
    }

    @Test(groups = {"regression", "login"})
    public void acceptedUsernamesListedTest() {
        String text = driver.findElement(By.id("login_credentials")).getText();
        Assert.assertTrue(text.contains("standard_user"));
        Assert.assertTrue(text.contains("locked_out_user"));
        Assert.assertTrue(text.contains("problem_user"));
    }

    @Test(groups = {"regression", "login"})
    public void passwordHintShownTest() {
        Assert.assertTrue(
                driver.findElement(By.className("login_password"))
                        .getText().contains("secret_sauce"));
    }

    @Test(groups = {"regression", "login"})
    public void browserTabTitleTest() {
        Assert.assertEquals(driver.getTitle(), "Swag Labs");
    }

    // ==========================================
    // LOGIN BEHAVIOUR
    // ==========================================

    @Test(groups = {"regression", "login"})
    public void enterKeySubmitsLoginTest() {

        LoginPage login = new LoginPage(driver);

        login.enterUsername("standard_user");
        login.enterPassword(PASSWORD);

        driver.findElement(By.id("password")).sendKeys(Keys.ENTER);

        getWait().until(ExpectedConditions.urlContains("inventory.html"));

        Assert.assertEquals(login.getHomeTitle(), "Products");
    }

    @Test(groups = {"regression", "login"})
    public void sessionSurvivesRefreshTest() {

        loginAs("standard_user");

        driver.navigate().refresh();

        getWait().until(ExpectedConditions.visibilityOfElementLocated(
                By.className("title")));

        Assert.assertEquals(
                new LoginPage(driver).getHomeTitle(), "Products");
    }

    @Test(dataProvider = "loginUsers", dataProviderClass = TestData.class,
            groups = {"regression", "login"})
    public void loginRedirectsToInventoryTest(String user) {

        loginAs(user);

        Assert.assertTrue(driver.getCurrentUrl().contains("inventory.html"));
    }

    @Test(dataProvider = "loginUsers", dataProviderClass = TestData.class,
            groups = {"regression", "login"})
    public void inventoryShowsSixProductsTest(String user) {

        loginAs(user);

        getWait().until(ExpectedConditions.visibilityOfElementLocated(
                By.className("inventory_item")));

        Assert.assertEquals(
                driver.findElements(By.className("inventory_item")).size(), 6);
    }
}
