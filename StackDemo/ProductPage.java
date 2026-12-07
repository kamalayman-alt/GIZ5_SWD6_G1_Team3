package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ProductPage {
    WebDriver driver;
    WebDriverWait wait;

    public ProductPage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public SignInPage navigateToSignInPage() {
        wait.until(ExpectedConditions.elementToBeClickable(By.id("signin"))).click();
        wait.until(ExpectedConditions.urlContains("signin"));
        return new SignInPage(driver);
    }

    public OrdersPage navigateToOrdersPage() {
        wait.until(ExpectedConditions.elementToBeClickable(By.id("orders"))).click();
        wait.until(ExpectedConditions.urlContains("orders"));
        return new OrdersPage(driver);
    }
}