
package Pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import java.time.Duration;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.TimeoutException;

public class LoginPage {

    WebDriver driver;

    // ---------- Locators ----------

    By username = By.id("user-name");
    By password = By.id("password");
    By loginButton = By.id("login-button");
    By homeTitle = By.className("title");

    // Error message locators
    By errorMessage = By.cssSelector("[data-test='error']");
    By errorCloseButton = By.cssSelector("[data-test='error-button']");

    // ---------- Constructor ----------

    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    // ---------- Login Actions ----------

    public void enterUsername(String user) {
        driver.findElement(username).sendKeys(user);
    }

    public void enterPassword(String pass) {
        driver.findElement(password).sendKeys(pass);
    }

    public void clickLogin() {
        driver.findElement(loginButton).click();
    }

    public void login(String user, String pass) {
        enterUsername(user);
        enterPassword(pass);
        clickLogin();
    }

    // ---------- Get Text Methods ----------

    public String getHomeTitle() {
        return driver.findElement(homeTitle).getText();
    }

    public String getErrorMessage() {
        return driver.findElement(errorMessage).getText();
    }

    // ---------- Display Validation Methods ----------

    public boolean isLoginPageDisplayed() {
        return driver.findElement(username).isDisplayed()
                && driver.findElement(password).isDisplayed()
                && driver.findElement(loginButton).isDisplayed();
    }

    public boolean isUsernameDisplayed() {
        return driver.findElement(username).isDisplayed();
    }

    public boolean isPasswordDisplayed() {
        return driver.findElement(password).isDisplayed();
    }

    public boolean isLoginButtonDisplayed() {
        return driver.findElement(loginButton).isDisplayed();
    }


    public boolean isErrorDisplayed() {
        try {
            WebDriverWait wait =
                    new WebDriverWait(driver, Duration.ofSeconds(10));

            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(errorMessage)
            );

            return true;

        } catch (TimeoutException e) {
            return false;
        }
    }


    // ---------- Input Validation Methods ----------

    public String getEnteredUsername() {
        return driver.findElement(username).getAttribute("value");
    }

    public String getEnteredPassword() {
        return driver.findElement(password).getAttribute("value");
    }

    public String getPasswordFieldType() {
        return driver.findElement(password).getAttribute("type");
    }

    // ---------- Error Handling ----------

    public void closeErrorMessage() {
        driver.findElement(errorCloseButton).click();
    }
}
