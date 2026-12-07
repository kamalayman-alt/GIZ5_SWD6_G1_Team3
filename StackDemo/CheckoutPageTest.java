package tests;

import baseTests.BaseTests;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.CheckoutPage;
import pages.HomePage;
import pages.SignInPage;

import java.util.List;

public class CheckoutPageTest extends BaseTests {

    private static final String FIRST_PRODUCT = "iPhone 12";
    private static final String SECOND_PRODUCT = "Pixel 2";
    private static final String ORDER_USER = "existing_orders_user";
    private static final String PASSWORD = "testingisfun99";

    @Test
    public void checkoutSummaryMatchesCartTest() {
        loginAs();

        double firstPrice = price(homePage.getProductPrice(FIRST_PRODUCT));
        double secondPrice = price(homePage.getProductPrice(SECOND_PRODUCT));

        CartPage cartPage = homePage.addProductToCart(FIRST_PRODUCT);
        homePage = cartPage.close();
        cartPage = homePage.addProductToCart(SECOND_PRODUCT);
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();

        Assert.assertTrue(driver.getCurrentUrl().contains("checkout"),
                "The checkout page was not opened from the cart");
        Assert.assertEquals(checkoutPage.getSummaryItemCount(), 2,
                "The checkout summary should count two items");
        Assert.assertTrue(checkoutPage.getSummaryItemTitles()
                        .containsAll(List.of(FIRST_PRODUCT, SECOND_PRODUCT)),
                "The checkout summary does not contain both products");
        Assert.assertEquals(checkoutPage.getSummaryItemQuantities(), List.of(1, 1),
                "Each product should have quantity 1 in the checkout summary");
        Assert.assertEquals(price(checkoutPage.getTotal()), firstPrice + secondPrice, 0.01,
                "The checkout total does not match the sum of the product prices");
    }

    private void loginAs() {
        homePage = new HomePage(driver);
        if (!homePage.isUserLoggedIn()) {
            SignInPage page = homePage.navigateToSignInPage();
            homePage = page.loginBy(ORDER_USER, PASSWORD);
        }
        Assert.assertEquals(homePage.getLoggedInUsername(), ORDER_USER, "Login failed");
    }

    private static double price(String text) {
        return Double.parseDouble(text.replace("$", "").replace(",", "").trim());
    }
}
