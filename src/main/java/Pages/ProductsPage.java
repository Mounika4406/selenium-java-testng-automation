package Pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class ProductsPage {

    WebDriver driver;
    WebDriverWait wait;

    // ---------- Locators : products list ----------
    By pageTitle = By.className("title");
    By inventoryItems = By.cssSelector("[data-test='inventory-item']");
    By itemName = By.cssSelector("[data-test='inventory-item-name']");
    By itemPrice = By.cssSelector("[data-test='inventory-item-price']");
    By itemDescription = By.cssSelector("[data-test='inventory-item-desc']");

    By sortDropdown = By.cssSelector("[data-test='product-sort-container']");
    By activeSortOption = By.cssSelector("[data-test='active-option']");

    // ---------- Locators : product details page ----------
    By detailBackButton = By.cssSelector("[data-test='back-to-products']");
    By detailAddButton = By.id("add-to-cart");
    By detailRemoveButton = By.id("remove");

    // ---------- Locators : side menu ----------
    By menuButton = By.id("react-burger-menu-btn");
    By menuCloseButton = By.id("react-burger-cross-btn");
    By menuItems = By.cssSelector(".bm-item.menu-item");
    By allItemsLink = By.id("inventory_sidebar_link");
    By aboutLink = By.id("about_sidebar_link");
    By logoutLink = By.id("logout_sidebar_link");
    By resetLink = By.id("reset_sidebar_link");

    public ProductsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ---------- Products list ----------

    public String getTitle() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(pageTitle)
        ).getText();
    }

    public int getProductCount() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(inventoryItems));
        return driver.findElements(inventoryItems).size();
    }

    public List<String> getProductNames() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(inventoryItems));
        List<String> names = new ArrayList<>();
        for (WebElement element : driver.findElements(itemName)) {
            names.add(element.getText());
        }
        return names;
    }

    public List<Double> getProductPrices() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(inventoryItems));
        List<Double> prices = new ArrayList<>();
        for (WebElement element : driver.findElements(itemPrice)) {
            prices.add(Double.parseDouble(element.getText().replace("$", "")));
        }
        return prices;
    }

    private WebElement itemByName(String name) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(inventoryItems));
        for (WebElement item : driver.findElements(inventoryItems)) {
            String text = item.findElement(itemName).getText();
            if (text.equals(name)) {
                return item;
            }
        }
        throw new NoSuchElementException("Product not found: " + name);
    }

    public String getPrice(String name) {
        return itemByName(name).findElement(itemPrice).getText();
    }

    public String getDescription(String name) {
        return itemByName(name).findElement(itemDescription).getText();
    }

    public String getAddButtonText(String name) {
        return itemByName(name).findElement(By.tagName("button")).getText();
    }

    // true only if the picture really loaded (not a broken image)
    public boolean isImageLoaded(String name) {
        WebElement image = itemByName(name).findElement(By.tagName("img"));
        try {
            return wait.until(d -> Boolean.TRUE.equals(
                    ((JavascriptExecutor) d).executeScript(
                            "return arguments[0].complete && arguments[0].naturalWidth > 0;",
                            image)));
        } catch (TimeoutException e) {
            return false;
        }
    }

    // ---------- Sorting ----------
    // value must be: az, za, lohi, hilo

    public void sortBy(String value) {
        new Select(wait.until(
                ExpectedConditions.visibilityOfElementLocated(sortDropdown)
        )).selectByValue(value);

        String label;
        switch (value) {
            case "za":   label = "Name (Z to A)"; break;
            case "lohi": label = "Price (low to high)"; break;
            case "hilo": label = "Price (high to low)"; break;
            default:     label = "Name (A to Z)";
        }
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                activeSortOption, label));
    }

    // ---------- Product details page ----------

    public void openProductDetails(String name) {
        itemByName(name).findElement(itemName).click();
        wait.until(ExpectedConditions.urlContains("inventory-item.html"));
    }

    public String getDetailName() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(itemName)
        ).getText();
    }

    public String getDetailPrice() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(itemPrice)
        ).getText();
    }

    public void clickDetailBack() {
        wait.until(ExpectedConditions.elementToBeClickable(detailBackButton)).click();
        wait.until(ExpectedConditions.urlContains("inventory.html"));
    }

    public void clickDetailAdd() {
        wait.until(ExpectedConditions.elementToBeClickable(detailAddButton)).click();
    }

    public void clickDetailRemove() {
        wait.until(ExpectedConditions.elementToBeClickable(detailRemoveButton)).click();
    }

    // ---------- Side menu ----------

    public void openMenu() {
        wait.until(ExpectedConditions.elementToBeClickable(menuButton)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(logoutLink));
    }

    public void closeMenu() {
        wait.until(ExpectedConditions.elementToBeClickable(menuCloseButton)).click();
    }

    public boolean isMenuClosed() {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(logoutLink));
    }

    public int getMenuItemCount() {
        return driver.findElements(menuItems).size();
    }

    public void clickAllItems() {
        wait.until(ExpectedConditions.elementToBeClickable(allItemsLink)).click();
    }

    public void clickAbout() {
        wait.until(ExpectedConditions.elementToBeClickable(aboutLink)).click();
    }

    public void clickResetAppState() {
        wait.until(ExpectedConditions.elementToBeClickable(resetLink)).click();
    }

    // ---------- Footer ----------
    // network must be: twitter, facebook, linkedin

    public boolean isSocialLinkDisplayed(String network) {
        return driver.findElement(
                By.cssSelector(".social_" + network + " a")).isDisplayed();
    }

    public String getSocialLinkHref(String network) {
        return driver.findElement(
                By.cssSelector(".social_" + network + " a")).getAttribute("href");
    }
}
