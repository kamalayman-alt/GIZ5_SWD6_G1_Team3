package tests;

import baseTests.BaseTests;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

import java.util.List;

public class ConfirmationPageTest extends BaseTests {
    private static final String FIRST_PRODUCT = "iPhone 12";
    private static final String ORDER_USER = "existing_orders_user";
    private static final String PASSWORD = "testingisfun99";

    @Test
    public void confirmationShowsPlacedOrderTest() {
        loginAs();

        double unitPrice = price(homePage.getProductPrice(FIRST_PRODUCT));

        CartPage cartPage = homePage.addProductToCart(FIRST_PRODUCT);
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();
        String checkoutTotal = checkoutPage.getTotal();

        checkoutPage.fillShippingAddress("kamal", "alfrid", "Giza ST", "Giza", "12345");
        ConfirmationPage confirmationPage = checkoutPage.submitOrder();

        Assert.assertEquals(confirmationPage.getSuccessMessage(),
                "Your Order has been successfully placed.", "The confirmation message is not correct");
        Assert.assertFalse(confirmationPage.getOrderNumber().isEmpty(),
                "The order number is not displayed");
        Assert.assertTrue(confirmationPage.getOrderNumber().matches("\\d+"),
                "The order number should be numeric");
        Assert.assertEquals(confirmationPage.getSummaryItemCount(), 1,
                "The confirmation summary should count one item");
        Assert.assertEquals(confirmationPage.getSummaryItemTitles(), List.of(FIRST_PRODUCT),
                "The confirmation summary shows a different product");
        Assert.assertEquals(price(confirmationPage.getSummaryTotal()), price(checkoutTotal), 0.01,
                "The confirmation total differs from the checkout total");
        Assert.assertEquals(price(confirmationPage.getSummaryTotal()), unitPrice, 0.01,
                "The confirmation total differs from the product page price");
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

