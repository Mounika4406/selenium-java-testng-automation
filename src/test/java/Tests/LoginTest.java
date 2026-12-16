
package Tests;

import Base.BaseClass;
import Pages.LoginPage;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class LoginTest extends BaseClass {

    // ==========================================
    // 1. DATA PROVIDERS
    // ==========================================

    // Positive login scenarios
    @DataProvider(name = "loginData")
    public Object[][] getLoginData() {

        return new Object[][] {

                {"standard_user", "secret_sauce"},
                {"problem_user", "secret_sauce"},
                {"performance_glitch_user", "secret_sauce"},
                {"visual_user", "secret_sauce"}

        };
    }

    // Negative login scenarios
    @DataProvider(name = "invalidLoginData")
    public Object[][] getInvalidLoginData() {

        return new Object[][] {

                {"standard_user", "wrong_password",
                        "Epic sadface: Username and password do not match any user in this service"},

                {"invalid_user", "secret_sauce",
                        "Epic sadface: Username and password do not match any user in this service"},

                {"invalid_user", "wrong_password",
                        "Epic sadface: Username and password do not match any user in this service"},

                {"locked_out_user", "secret_sauce",
                        "Epic sadface: Sorry, this user has been locked out."},

                {"", "secret_sauce",
                        "Epic sadface: Username is required"},

                {"standard_user", "",
                        "Epic sadface: Password is required"},

                {"", "",
                        "Epic sadface: Username is required"}

        };
    }

    // ==========================================
    // 2. POSITIVE LOGIN TESTS
    // ==========================================

    @Test(dataProvider = "loginData",
            groups = {"smoke", "regression"},
            description = "Verify login with valid credentials")
    public void validLoginTest(String user, String pass) {

        LoginPage login = new LoginPage(driver);

        login.login(user, pass);

        Assert.assertEquals(
                login.getHomeTitle(),
                "Products",
                "Login should navigate to Products page"
        );
    }

    // ==========================================
    // 3. NEGATIVE LOGIN TESTS
    // ==========================================

    @Test(dataProvider = "invalidLoginData",
            groups = {"regression"},
            description = "Verify login error messages")
    public void invalidLoginTest(
            String user,
            String pass,
            String expectedError) {

        LoginPage login = new LoginPage(driver);

        login.login(user, pass);

        Assert.assertEquals(
                login.getErrorMessage(),
                expectedError,
                "Incorrect login error message"
        );
    }

    // ==========================================
    // 4. LOGIN PAGE UI TESTS
    // ==========================================

    @Test(groups = {"regression"})
    public void loginPageIsDisplayedTest() {

        LoginPage login = new LoginPage(driver);

        Assert.assertTrue(
                login.isLoginPageDisplayed(),
                "Login page should be displayed"
        );
    }

    @Test(groups = {"regression"})
    public void usernameFieldDisplayedTest() {

        LoginPage login = new LoginPage(driver);

        Assert.assertTrue(
                login.isUsernameDisplayed(),
                "Username field should be displayed"
        );
    }

    @Test(groups = {"regression"})
    public void passwordFieldDisplayedTest() {

        LoginPage login = new LoginPage(driver);

        Assert.assertTrue(
                login.isPasswordDisplayed(),
                "Password field should be displayed"
        );
    }

    @Test(groups = {"regression"})
    public void loginButtonDisplayedTest() {

        LoginPage login = new LoginPage(driver);

        Assert.assertTrue(
                login.isLoginButtonDisplayed(),
                "Login button should be displayed"
        );
    }

    // ==========================================
    // 5. INPUT FIELD TESTS
    // ==========================================

    @Test(groups = {"regression"})
    public void usernameAcceptsInputTest() {

        LoginPage login = new LoginPage(driver);

        login.enterUsername("standard_user");

        Assert.assertEquals(
                login.getEnteredUsername(),
                "standard_user"
        );
    }

    @Test(groups = {"regression"})
    public void passwordAcceptsInputTest() {

        LoginPage login = new LoginPage(driver);

        login.enterPassword("secret_sauce");

        Assert.assertEquals(
                login.getEnteredPassword(),
                "secret_sauce"
        );
    }

    @Test(groups = {"regression"})
    public void passwordMaskingTest() {

        LoginPage login = new LoginPage(driver);

        Assert.assertEquals(
                login.getPasswordFieldType(),
                "password",
                "Password should be masked"
        );
    }

    // ==========================================
    // 6. ERROR MESSAGE TESTS
    // ==========================================

    @Test(groups = {"regression"})
    public void errorMessageDisplayedTest() {

        LoginPage login = new LoginPage(driver);

        login.login("wrong_user", "wrong_password");

        Assert.assertTrue(
                login.isErrorDisplayed(),
                "Error message should be displayed"
        );
    }


    @Test(groups = {"regression"})
    public void closeErrorMessageTest() {

        LoginPage login = new LoginPage(driver);

        login.enterUsername("standard_user");
        login.enterPassword("wrong_password");
        login.clickLogin();

        Assert.assertTrue(
                login.isErrorDisplayed(),
                "Error should appear before closing"
        );

        login.closeErrorMessage();

        Assert.assertFalse(
                login.isErrorDisplayed(),
                "Error message should disappear after closing"
        );
    }

}
