package Pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class CheckoutPage {

    WebDriver driver;
    WebDriverWait wait;

    // Locators
    By checkoutButton = By.id("checkout");

    By firstName = By.id("first-name");

    By lastName = By.id("last-name");

    By postalCode = By.id("postal-code");

    By continueButton = By.id("continue");

    By finishButton = By.id("finish");

    By successMessage =
            By.className("complete-header");

    // New locators
    By errorMessage = By.cssSelector("[data-test='error']");
    By errorCloseButton = By.cssSelector("[data-test='error-button']");
    By cancelButton = By.id("cancel");
    By pageTitle = By.className("title");
    By subtotalLabel = By.className("summary_subtotal_label");
    By taxLabel = By.className("summary_tax_label");
    By totalLabel = By.className("summary_total_label");
    By paymentInfo = By.cssSelector("[data-test='payment-info-value']");
    By shippingInfo = By.cssSelector("[data-test='shipping-info-value']");
    By completeText = By.className("complete-text");
    By backHomeButton = By.id("back-to-products");
    By overviewItemName = By.className("inventory_item_name");
    By overviewItemPrice = By.className("inventory_item_price");

    // Constructor
    public CheckoutPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ---------- small helpers ----------

    private void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    private void type(By locator, String text) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(locator))
                .sendKeys(text);
    }

    private String textOf(By locator) {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(locator)
        ).getText();
    }

    private double money(String text) {
        return Double.parseDouble(
                text.substring(text.indexOf('$') + 1).trim());
    }

    // ---------- Original actions ----------

    public void clickCheckout() {
        click(checkoutButton);
    }

    public void enterFirstName(String first) {
        type(firstName, first);
    }

    public void enterLastName(String last) {
        type(lastName, last);
    }

    public void enterPostalCode(String postal) {
        type(postalCode, postal);
    }

    public void clickContinue() {
        click(continueButton);
    }

    public void clickFinish() {
        click(finishButton);
    }

    public String getSuccessMessage() {
        return textOf(successMessage);
    }

    // Complete checkout in one method

    public void completeCheckout(
            String first, String last, String postal) {

        clickCheckout();

        enterFirstName(first);

        enterLastName(last);

        enterPostalCode(postal);

        clickContinue();

        clickFinish();
    }

    // ---------- New actions ----------

    // fills the 3 fields (does NOT click continue)
    public void fillInformation(String first, String last, String postal) {
        enterFirstName(first);
        enterLastName(last);
        enterPostalCode(postal);
    }

    public String getPageTitle() {
        return textOf(pageTitle);
    }

    public void clickCancel() {
        click(cancelButton);
    }

    public void clickBackHome() {
        click(backHomeButton);
    }

    // ---------- Errors ----------

    public String getErrorMessage() {
        return textOf(errorMessage);
    }

    public boolean isErrorPresent() {
        return !driver.findElements(errorMessage).isEmpty();
    }

    public void closeError() {
        click(errorCloseButton);
    }

    // ---------- Step one form checks ----------

    public boolean isFieldDisplayed(String fieldId) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id(fieldId))).isDisplayed();
    }

    public String getPlaceholder(String fieldId) {
        return driver.findElement(By.id(fieldId)).getAttribute("placeholder");
    }

    // ---------- Overview page ----------

    public List<String> getOverviewItemNames() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(subtotalLabel));
        List<String> names = new ArrayList<>();
        for (WebElement element : driver.findElements(overviewItemName)) {
            names.add(element.getText());
        }
        return names;
    }

    public List<String> getOverviewItemPrices() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(subtotalLabel));
        List<String> prices = new ArrayList<>();
        for (WebElement element : driver.findElements(overviewItemPrice)) {
            prices.add(element.getText());
        }
        return prices;
    }

    public double getSubtotal() {
        return money(textOf(subtotalLabel));
    }

    public double getTax() {
        return money(textOf(taxLabel));
    }

    public double getTotal() {
        return money(textOf(totalLabel));
    }

    public String getPaymentInfo() {
        return textOf(paymentInfo);
    }

    public String getShippingInfo() {
        return textOf(shippingInfo);
    }

    // ---------- Complete page ----------

    public String getCompleteText() {
        return textOf(completeText);
    }
}
