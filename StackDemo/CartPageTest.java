package tests;

import baseTests.BaseTests;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CartPage;

import java.util.List;

public class CartPageTest  extends BaseTests {
    private static final String FIRST_PRODUCT = "iPhone 12";
    private static final String SECOND_PRODUCT = "Pixel 2";

    @Test
    public void addProductsToCartTest() {
        double firstPrice = price(homePage.getProductPrice(FIRST_PRODUCT));
        double secondPrice = price(homePage.getProductPrice(SECOND_PRODUCT));

        CartPage cartPage = homePage.addProductToCart(FIRST_PRODUCT);
        homePage = cartPage.close();
        cartPage = homePage.addProductToCart(SECOND_PRODUCT);

        Assert.assertEquals(cartPage.getItemCount(), 2, "The cart should contain two products");
        Assert.assertEquals(cartPage.getBagQuantity(), 2, "The bag badge should show 2");
        Assert.assertTrue(cartPage.getItemTitles().containsAll(List.of(FIRST_PRODUCT, SECOND_PRODUCT)),
                "The cart does not contain both products");
        Assert.assertEquals(cartPage.getItemQuantity(FIRST_PRODUCT), 1,
                "The first product should have quantity 1");
        Assert.assertEquals(cartPage.getItemQuantity(SECOND_PRODUCT), 1,
                "The second product should have quantity 1");
        Assert.assertEquals(price(cartPage.getSubtotal()), firstPrice + secondPrice, 0.01,
                "The cart subtotal does not match the sum of the product prices");
    }

    private static double price(String text) {
        return Double.parseDouble(text.replace("$", "").replace(",", "").trim());
    }
}

