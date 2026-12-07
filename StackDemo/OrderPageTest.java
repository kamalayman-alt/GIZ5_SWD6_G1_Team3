package tests;

import baseTests.BaseTests;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;
import java.time.Duration;
public class OrderPageTest extends BaseTests {
    private static final String USER = "existing_orders_user";
    private static final String PASSWORD = "testingisfun99";
    @Test
    public void ordersListDisplaysExistingOrdersTest() {
        login(USER);
        OrdersPage orders = openOrders();

        int count = orders.getOrdersCount();
        Assert.assertTrue(count >= 5, "Expected at least five orders, found " + count);
        for (int i = 0; i < count; i++) {
            Assert.assertFalse(orders.getOrderPlacedDate(i).isEmpty(), "Order " + i + " has no date");
            Assert.assertFalse(orders.getOrderTotal(i).isEmpty(), "Order " + i + " has no total");
            Assert.assertTrue(orders.getDeliveryStatus(i).startsWith("Delivered"),
                    "Order " + i + " has no delivery status");
            Assert.assertTrue(orders.getOrderItemCount(i) > 0, "Order " + i + " has no products");
        }
    }

    @Test
    public void emptyOrdersStateTest() {
        clearSession();
        login("demouser");
        OrdersPage orders = openOrders();

        Assert.assertEquals(orders.getOrdersCount(), 0, "A user without orders should see an empty list");
        Assert.assertTrue(orders.isEmptyStateDisplayed(), "The empty orders message is not displayed");
    }

@Test
    public void ordersPageRequiresSignInTest() {
        clearSession();
        driver.get("https://bstackdemo.com/orders");

        new WebDriverWait(driver, Duration.ofSeconds(20))
                .until(ExpectedConditions.urlContains("signin"));

        Assert.assertTrue(driver.getCurrentUrl().contains("orders=true"),
                "The sign-in page does not remember where the user came from");
        signInPage = new SignInPage(driver);
        Assert.assertTrue(signInPage.isUsernameFieldDisplayed(), "The username field is not displayed");
        Assert.assertTrue(signInPage.isLoginButtonDisplayed(), "The login button is not displayed");
    }
    private void login(String username) {
        homePage = new HomePage(driver);
        if (homePage.isUserLoggedIn()) {
            if (homePage.getLoggedInUsername().equals(username)) {
                return;
            }
            homePage.clickLogout();
        }
        SignInPage page = homePage.navigateToSignInPage();
        homePage = page.loginBy(username, PASSWORD);
        Assert.assertEquals(homePage.getLoggedInUsername(), username, "Login failed");
    }

    private OrdersPage openOrders() {
        return new ProductPage(driver).navigateToOrdersPage();
    }

    private OrdersPage openSeededOrders() {
        // The seeded orders come from the site API; drop local orders so the API orders are first.
        ((JavascriptExecutor) driver).executeScript("window.sessionStorage.removeItem('userOrders');");
        driver.get("https://bstackdemo.com/orders");
        return new OrdersPage(driver);
    }

    private void clearSession() {
        ((JavascriptExecutor) driver).executeScript("window.sessionStorage.clear();");
        driver.get("https://bstackdemo.com/");
    }

    private static double price(String text) {
        return Double.parseDouble(text.replace("$", "").replace(",", "").trim());
    }

}