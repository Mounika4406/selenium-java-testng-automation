
package Tests;

import Base.BaseClass;
import Pages.LoginPage;
import Pages.LogoutPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LogoutTest extends BaseClass {

    @Test
    public void verifyLogout() {

        // Login
        LoginPage login = new LoginPage(driver);

        login.login("standard_user", "secret_sauce");

        // Logout
        LogoutPage logout = new LogoutPage(driver);

        logout.logout();

        // Verify login page is displayed
        Assert.assertTrue(
                driver.findElement(
                        org.openqa.selenium.By.id("login-button")
                ).isDisplayed()
        );
    }
}
