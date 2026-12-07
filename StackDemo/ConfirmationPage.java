package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class ConfirmationPage {
    WebDriver driver;
    WebDriverWait wait;

    By messageBy = By.id("confirmation-message");
    By orderNumberBy = By.cssSelector("#checkout-app strong");
    By summaryItemCountBy = By.cssSelector(".layout-cart .cart-section-heading");
    By summaryItemTitleBy = By.cssSelector(".layout-cart .product-title");
    By totalBy = By.cssSelector(".layout-cart .cart-priceItem-value");

    public ConfirmationPage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.visibilityOfElementLocated(messageBy));
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(messageBy)).getText().trim();
    }

    public String getOrderNumber() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(orderNumberBy)).getText().trim();
    }

    public int getSummaryItemCount() {
        return Integer.parseInt(getText(summaryItemCountBy).split("\\s+")[0]);
    }

    public List<String> getSummaryItemTitles() {
        List<String> titles = new ArrayList<>();
        for (WebElement title : driver.findElements(summaryItemTitleBy)) {
            titles.add(title.getText().trim());
        }
        return titles;
    }

    public String getSummaryTotal() {
        return getText(totalBy);
    }

    private String getText(By elementBy) {
        return wait.until(d -> {
            String text = d.findElement(elementBy).getText().trim();
            return text.isEmpty() ? null : text;
        });
    }
}
