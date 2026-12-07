package tests;

import baseTests.BaseTests;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class SignInPageTest extends BaseTests {
    @Test
    public void signInPageFieldsDisplayedTest() {
        signInPage = homePage.navigateToSignInPage();
        Assert.assertTrue(signInPage.isUsernameFieldDisplayed(), "Username field is not displayed");
        Assert.assertTrue(signInPage.isPasswordFieldDisplayed(), "Password field is not displayed");
        Assert.assertTrue(signInPage.isLoginButtonDisplayed(), "Login button is not displayed");
        System.out.println("Sign In page fields are displayed");
    }

    @Test
    public void validLoginTest() {
        signInPage = homePage.navigateToSignInPage();
        homePage = signInPage.loginBy("demouser", "testingisfun99");
        Assert.assertEquals(homePage.getLoggedInUsername(), "demouser", "Logged in username is not correct");
        Assert.assertTrue(driver.getCurrentUrl().contains("signin=true"), "URL is not correct after login");
        Assert.assertEquals(homePage.getSignInButtonText(), homePage.getExpectedLogoutText(), "Logout button is not displayed");
        System.out.println("Valid login passed");
    }
    @Test
    public void lockedUserLoginTest() {
        signInPage = homePage.navigateToSignInPage();
        signInPage.loginBy("locked_user", "testingisfun99");
        Assert.assertEquals(signInPage.getActualErrorMessage(), signInPage.getExpectErrorMessageLocked(), "Error message is not correct");
        System.out.println("Locked user shows: " + signInPage.getActualErrorMessage());
    }

    @Test
    public void invalidUsernameTest() {
        signInPage = homePage.navigateToSignInPage();
        signInPage.typeUsername("wronguser");
        signInPage.selectPassword("testingisfun99");
        signInPage.clickLoginButton();
        Assert.assertEquals(signInPage.getActualErrorMessage(), signInPage.getExpectErrorMessageUsername(), "Error message is not correct");
        System.out.println("Invalid username shows: " + signInPage.getActualErrorMessage());
    }

    @Test
    public void invalidPasswordTest() {
        signInPage = homePage.navigateToSignInPage();
        signInPage.selectUsername("demouser");
        signInPage.typePassword("wrongpass");
        signInPage.clickLoginButton();
        Assert.assertEquals(signInPage.getActualErrorMessage(), signInPage.getExpectErrorMessagePassword(), "Error message is not correct");
        System.out.println("Invalid password shows: " + signInPage.getActualErrorMessage());
    }

    @Test
    public void tabKeepsTypedUsernameTest() {
        signInPage = homePage.navigateToSignInPage();
        // First Tab: confirms the typed username
        signInPage.typeUsernameAndPressTab("wronguser");
        Assert.assertTrue(signInPage.getUsernameFieldText().contains("wronguser"), "Typed username was cleared after Tab");
        // Second Tab: moves focus to the password field
        signInPage.pressTab();
        Assert.assertTrue(signInPage.isPasswordInputFocused(), "Focus did not move to the password field after the second Tab");
        signInPage.selectPassword("testingisfun99");
        signInPage.clickLoginButton();
        Assert.assertEquals(signInPage.getActualErrorMessage(), signInPage.getExpectErrorMessageUsername(), "Error message is not correct");
        System.out.println("First Tab kept the typed username, second Tab moved to password");
    }

    @DataProvider(name = "allUsers")
    public Object[][] getAllUsers() {
        return new Object[][]{
                {"demouser", "positive"},
                {"image_not_loading_user", "positive"},
                {"existing_orders_user", "positive"},
                {"fav_user", "positive"},
                {"locked_user", "locked"}
        };
    }

    @Test(dataProvider = "allUsers")
    public void loginWithAllUsersTest(String username, String scenario) {
        signInPage = homePage.navigateToSignInPage();
        homePage = signInPage.loginBy(username, "testingisfun99");
        switch (scenario) {
            case "positive":
                Assert.assertEquals(homePage.getLoggedInUsername(), username, "Logged in username is not correct");
                Assert.assertTrue(driver.getCurrentUrl().contains("signin=true"), "URL is not correct after login");
                break;
            case "locked":
                Assert.assertEquals(signInPage.getActualErrorMessage(), signInPage.getExpectErrorMessageLocked(), "Error message is not correct");
                break;
        }
        System.out.println(username + " -> " + scenario + " passed");
    }

    @AfterMethod(alwaysRun = true)
    public void logoutIfLoggedIn() {
        if (homePage.isUserLoggedIn()) {
            homePage.clickLogout();
        }
    }
}

