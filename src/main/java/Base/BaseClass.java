package Base;

import Pages.LoginPage;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class BaseClass {

    public WebDriver driver;

    public static final String BASE_URL = "https://www.saucedemo.com/";
    public static final String PASSWORD = "secret_sauce";

    // Browser Setup (browser comes from testng.xml, default = chrome)
    @Parameters("browser")
    @BeforeMethod(alwaysRun = true)
    public void setup(@Optional("chrome") String browser) {

        driver = createDriver(browser);

        driver.manage().window().maximize();

        driver.manage().timeouts()
                .pageLoadTimeout(Duration.ofSeconds(30));

        driver.get(BASE_URL);

        System.out.println("Browser opened successfully: " + browser);

        // Wait until login page is loaded
        getWait().until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("user-name")
                )
        );

        pauseForDemo("SauceDemo login page loaded");
    }

    // Creates Chrome / Firefox / Edge. Add -Dheadless=true to run without a window.
    private WebDriver createDriver(String browser) {

        boolean headless = Boolean.getBoolean("headless");

        switch (browser.toLowerCase()) {

            case "firefox": {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) {
                    options.addArguments("-headless");
                }
                return new FirefoxDriver(options);
            }

            case "edge": {
                EdgeOptions options = new EdgeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                    options.addArguments("--window-size=1920,1080");
                }
                return new EdgeDriver(options);
            }

            default: {
                ChromeOptions options = new ChromeOptions();

                // Disable Chrome Password Manager
                Map<String, Object> prefs = new HashMap<>();
                prefs.put("credentials_enable_service", false);
                prefs.put("profile.password_manager_enabled", false);
                prefs.put("profile.password_manager_leak_detection", false);
                options.setExperimentalOption("prefs", prefs);

                if (headless) {
                    options.addArguments("--headless=new");
                    options.addArguments("--window-size=1920,1080");
                }
                return new ChromeDriver(options);
            }
        }
    }

    // Login helper used by most new tests (waits until Products page opens)
    public void loginAs(String user) {

        new LoginPage(driver).login(user, PASSWORD);

        getWait().until(
                ExpectedConditions.urlContains("inventory.html")
        );
    }

    // Explicit Wait
    public WebDriverWait getWait() {

        return new WebDriverWait(
                driver,
                Duration.ofSeconds(15)
        );
    }

    // Configurable Demo Pause
    public void pauseForDemo(String message) {

        System.out.println("================================");
        System.out.println("QA TEST STEP: " + message);
        System.out.println("================================");

        // Sleep only when demo mode is enabled
        if (Boolean.getBoolean("demoMode")) {

            try {

                Thread.sleep(5000);

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

                throw new RuntimeException(e);
            }
        }
    }

    // Handle JavaScript Alert - Accept
    public void acceptJavaScriptAlert() {

        try {

            Alert alert = new WebDriverWait(
                    driver,
                    Duration.ofSeconds(10)
            ).until(ExpectedConditions.alertIsPresent());

            System.out.println(
                    "POPUP MESSAGE: " + alert.getText()
            );

            pauseForDemo("JavaScript alert detected");

            alert.accept();

            System.out.println("Alert accepted");

        } catch (TimeoutException e) {

            System.out.println("No JavaScript alert appeared");
        }
    }

    // Handle JavaScript Alert - Dismiss
    public void dismissJavaScriptAlert() {

        try {

            Alert alert = new WebDriverWait(
                    driver,
                    Duration.ofSeconds(10)
            ).until(ExpectedConditions.alertIsPresent());

            System.out.println(
                    "POPUP MESSAGE: " + alert.getText()
            );

            alert.dismiss();

            System.out.println("Alert dismissed");

        } catch (TimeoutException e) {

            System.out.println("No JavaScript alert appeared");
        }
    }

    // Browser Teardown
    @AfterMethod(alwaysRun = true)
    public void tearDown() {

        if (driver != null) {

            try {

                pauseForDemo("Test execution completed");

            } finally {

                driver.quit();

                driver = null;

                System.out.println("Browser closed");
            }
        }
    }
}
