package Tests;

import Pages.AddToCartPage;
import org.testng.annotations.DataProvider;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Shared product list + DataProviders used by the new test classes
public class TestData {

    // Same order as the website's default sort (A to Z)
    public static final String[] SLUGS = {
            "sauce-labs-backpack",
            "sauce-labs-bike-light",
            "sauce-labs-bolt-t-shirt",
            "sauce-labs-fleece-jacket",
            "sauce-labs-onesie",
            "test.allthethings()-t-shirt-(red)"
    };

    public static final String[] NAMES = {
            "Sauce Labs Backpack",
            "Sauce Labs Bike Light",
            "Sauce Labs Bolt T-Shirt",
            "Sauce Labs Fleece Jacket",
            "Sauce Labs Onesie",
            "Test.allTheThings() T-Shirt (Red)"
    };

    public static final String[] PRICES = {
            "29.99", "9.99", "15.99", "49.99", "7.99", "15.99"
    };

    // ---------- DataProviders ----------

    // slug, name, price  -> 6 rows
    @DataProvider(name = "products")
    public static Object[][] products() {
        Object[][] data = new Object[SLUGS.length][];
        for (int i = 0; i < SLUGS.length; i++) {
            data[i] = new Object[]{SLUGS[i], NAMES[i], PRICES[i]};
        }
        return data;
    }

    // 1..6
    @DataProvider(name = "productCounts")
    public static Object[][] productCounts() {
        return new Object[][]{{1}, {2}, {3}, {4}, {5}, {6}};
    }

    // 2..6
    @DataProvider(name = "productCountsFromTwo")
    public static Object[][] productCountsFromTwo() {
        return new Object[][]{{2}, {3}, {4}, {5}, {6}};
    }

    // every user that can log in (locked_out_user cannot)
    @DataProvider(name = "loginUsers")
    public static Object[][] loginUsers() {
        return new Object[][]{
                {"standard_user"},
                {"problem_user"},
                {"performance_glitch_user"},
                {"visual_user"},
                {"error_user"}
        };
    }

    // user, slug, name, price -> 3 users x 6 products = 18 rows
    @DataProvider(name = "userAndProduct")
    public static Object[][] userAndProduct() {
        String[] users = {"standard_user", "performance_glitch_user", "visual_user"};
        Object[][] data = new Object[users.length * SLUGS.length][];
        int row = 0;
        for (String user : users) {
            for (int i = 0; i < SLUGS.length; i++) {
                data[row++] = new Object[]{user, SLUGS[i], NAMES[i], PRICES[i]};
            }
        }
        return data;
    }

    // ---------- Helpers ----------

    // adds the first n products (in website order)
    public static void addFirst(AddToCartPage cart, int n) {
        for (int i = 0; i < n; i++) {
            cart.addProduct(SLUGS[i]);
        }
    }

    public static double subtotalOfFirst(int n) {
        BigDecimal sum = BigDecimal.ZERO;
        for (int i = 0; i < n; i++) {
            sum = sum.add(new BigDecimal(PRICES[i]));
        }
        return sum.doubleValue();
    }

    // website tax = 8 percent, rounded to 2 decimals
    public static double taxOf(double subtotal) {
        return BigDecimal.valueOf(subtotal)
                .multiply(new BigDecimal("0.08"))
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    public static double totalOf(double subtotal) {
        return BigDecimal.valueOf(subtotal)
                .add(BigDecimal.valueOf(taxOf(subtotal)))
                .doubleValue();
    }
}
