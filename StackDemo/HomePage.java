package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.SignInPage;

import java.time.Duration;

public class HomePage {
    WebDriver driver;
    WebDriverWait wait;
    By productsFoundBy = By.className("products-found");
    By signInButtonBy = By.id("signin");
    By loggedInUsernameBy = By.className("username");
    String expectedLogoutText = "Logout";

    public HomePage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public boolean isProductsFoundDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(productsFoundBy)).isDisplayed();
    }

    public SignInPage navigateToSignInPage() {
        By signInBy = By.id("signin");
        for (int attempt = 0; attempt < 3; attempt++) {
            wait.until(ExpectedConditions.elementToBeClickable(signInBy)).click();
            try {
                new WebDriverWait(driver, Duration.ofSeconds(3))
                        .until(ExpectedConditions.urlContains("signin"));
                return new SignInPage(driver);
            } catch (TimeoutException ignored) {
                // The first click can be lost while the single-page app is still loading.
            }
        }
        throw new IllegalStateException("Could not open the sign-in page");
    }

    public String getLoggedInUsername() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(loggedInUsernameBy)).getText();
    }

    public String getSignInButtonText() {
        return driver.findElement(signInButtonBy).getText();
    }

    public String getExpectedLogoutText() {
        return expectedLogoutText;
    }

    public boolean isUserLoggedIn() {
        return !driver.findElements(loggedInUsernameBy).isEmpty();
    }

    public void clickLogout() {
        wait.until(ExpectedConditions.elementToBeClickable(signInButtonBy)).click();
        wait.until(ExpectedConditions.textToBe(signInButtonBy, "Sign In"));
    }

    public String getProductPrice(String productTitle) {
        return getProductCard(productTitle)
                .findElement(By.cssSelector(".shelf-item__price .val"))
                .getText()
                .trim();
    }

    public String getProductTitle(String productTitle) {
        return getProductCard(productTitle)
                .findElement(By.className("shelf-item__title"))
                .getText()
                .trim();
    }

    public CartPage addProductToCart(String productTitle) {
        getProductCard(productTitle).findElement(By.cssSelector(".shelf-item__buy-btn")).click();
        return new CartPage(driver);
    }

    private WebElement getProductCard(String productTitle) {
        By productCardBy = By.xpath("//div[@class='shelf-item'][.//p[contains(@class,'shelf-item__title')"
                + " and normalize-space()='" + productTitle + "']]");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(productCardBy));
    }
}
