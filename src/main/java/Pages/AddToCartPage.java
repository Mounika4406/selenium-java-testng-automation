package Pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class AddToCartPage {

    WebDriver driver;
    WebDriverWait wait;

    // Locators
    By addToCartButton =
            By.id("add-to-cart-sauce-labs-backpack");

    By cartIcon =
            By.className("shopping_cart_link");

    By cartBadge =
            By.className("shopping_cart_badge");

    By cartItem =
            By.className("inventory_item_name");

    By cartList = By.className("cart_list");
    By cartItems = By.className("cart_item");
    By cartQuantity = By.className("cart_quantity");
    By cartItemPrice = By.className("inventory_item_price");
    By continueShoppingButton = By.id("continue-shopping");
    By pageTitle = By.className("title");
    By quantityLabel = By.className("cart_quantity_label");
    By descriptionLabel = By.className("cart_desc_label");

    // Constructor
    public AddToCartPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ---------- Original actions (unchanged) ----------

    public void addProductToCart() {
        driver.findElement(addToCartButton).click();
    }

    public String getCartCount() {
        return driver.findElement(cartBadge).getText();
    }

    public void openCart() {
        driver.findElement(cartIcon).click();
    }

    public String getCartProductName() {
        return driver.findElement(cartItem).getText();
    }

    // ---------- New: works for ANY product ----------
    // slug example: "sauce-labs-backpack"

    public void addProduct(String slug) {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.id("add-to-cart-" + slug))).click();
    }

    public void removeProduct(String slug) {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.id("remove-" + slug))).click();
    }

    public String getAddButtonText(String slug) {
        return driver.findElement(By.id("add-to-cart-" + slug)).getText();
    }

    public String getRemoveButtonText(String slug) {
        return driver.findElement(By.id("remove-" + slug)).getText();
    }

    // ---------- Cart badge ----------

    public boolean isCartBadgeDisplayed() {
        return !driver.findElements(cartBadge).isEmpty();
    }

    // returns 0 when the badge is not shown
    public int getCartCountAsInt() {
        List<WebElement> badges = driver.findElements(cartBadge);
        if (badges.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(badges.get(0).getText());
    }

    // ---------- Cart page ----------

    private void waitForCartPage() {
        wait.until(ExpectedConditions.presenceOfElementLocated(cartList));
    }

    public String getPageTitle() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(pageTitle)
        ).getText();
    }

    public List<String> getCartItemNames() {
        waitForCartPage();
        return textOf(cartItem);
    }

    public List<String> getCartItemPrices() {
        waitForCartPage();
        return textOf(cartItemPrice);
    }

    public List<String> getCartQuantities() {
        waitForCartPage();
        return textOf(cartQuantity);
    }

    public int getCartItemCount() {
        waitForCartPage();
        return driver.findElements(cartItems).size();
    }

    public String getQuantityLabel() {
        return driver.findElement(quantityLabel).getText();
    }

    public String getDescriptionLabel() {
        return driver.findElement(descriptionLabel).getText();
    }

    public void clickContinueShopping() {
        wait.until(ExpectedConditions.elementToBeClickable(
                continueShoppingButton)).click();
    }

    public void refreshPage() {
        driver.navigate().refresh();
    }

    private List<String> textOf(By locator) {
        List<String> texts = new ArrayList<>();
        for (WebElement element : driver.findElements(locator)) {
            texts.add(element.getText());
        }
        return texts;
    }
}
