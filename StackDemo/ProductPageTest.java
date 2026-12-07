package tests;

import baseTests.BaseTests;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.ProductPage;

public class ProductPageTest extends BaseTests {

    @Test
    public void productPageOpensSignInPageTest() {
        signInPage = new ProductPage(driver).navigateToSignInPage();

        Assert.assertTrue(driver.getCurrentUrl().contains("signin"),
                "The sign-in page was not opened from the product page");
        Assert.assertTrue(signInPage.isUsernameFieldDisplayed(), "The username field is not displayed");
        Assert.assertTrue(signInPage.isPasswordFieldDisplayed(), "The password field is not displayed");
        Assert.assertTrue(signInPage.isLoginButtonDisplayed(), "The login button is not displayed");
    }
}
