
package Pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

public class LogoutPage {

    WebDriver driver;

    WebDriverWait wait;

    // Locators
    By menuButton =
            By.id("react-burger-menu-btn");

    By logoutButton =
            By.id("logout_sidebar_link");

    // Constructor
    public LogoutPage(WebDriver driver) {

        this.driver = driver;

        wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(10)
        );
    }

    // Actions

    public void clickMenu() {

        driver.findElement(menuButton).click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        logoutButton
                )
        );
    }

    public void clickLogout() {

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        logoutButton
                )
        ).click();
    }

    public void logout() {

        clickMenu();

        clickLogout();
    }
}
