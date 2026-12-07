package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CartPage {
    WebDriver driver;
    WebDriverWait wait;

    By cartBy = By.cssSelector(".float-cart.float-cart--open");
    By cartItemBy = By.cssSelector(".float-cart__shelf-container .shelf-item");
    By itemTitleBy = By.cssSelector(".shelf-item__details .title");
    By subtotalBy = By.cssSelector(".float-cart__footer .sub-price__val");
    By checkoutButtonBy = By.cssSelector(".float-cart__footer .buy-btn");
    By closeButtonBy = By.cssSelector(".float-cart__close-btn");

    public CartPage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.visibilityOfElementLocated(cartBy));
    }

    public int getItemCount() {
        return getCartItems().size();
    }

    public int getBagQuantity() {
        String quantity = wait.until(d -> {
            String text = d.findElement(By.className("bag__quantity")).getText().trim();
            return text.isEmpty() ? null : text;
        });
        return Integer.parseInt(quantity);
    }

    public List<String> getItemTitles() {
        List<String> titles = new ArrayList<>();
        for (WebElement item : getCartItems()) {
            titles.add(item.findElement(itemTitleBy).getText().trim());
        }
        return titles;
    }

    public String getItemPrice(String productTitle) {
        return getItem(productTitle).findElement(By.cssSelector(".shelf-item__price p")).getText().trim();
    }

    public int getItemQuantity(String productTitle) {
        String description = getItem(productTitle)
                .findElement(By.cssSelector(".shelf-item__details .desc"))
                .getText();
        Matcher matcher = Pattern.compile("Quantity:\\s*(\\d+)").matcher(description);
        if (!matcher.find()) {
            throw new IllegalStateException("Quantity was not shown for " + productTitle);
        }
        return Integer.parseInt(matcher.group(1));
    }

    public String getSubtotal() {
        return wait.until(d -> {
            String text = d.findElement(subtotalBy).getText().trim();
            return text.isEmpty() ? null : text;
        });
    }

    public CheckoutPage proceedToCheckout() {
        wait.until(ExpectedConditions.elementToBeClickable(checkoutButtonBy)).click();
        return new CheckoutPage(driver);
    }

    public HomePage close() {
        WebElement closeButton = wait.until(ExpectedConditions.elementToBeClickable(closeButtonBy));
        // The site header overlaps the top of the cart drawer, so a regular click can hit the header instead.
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", closeButton);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(cartBy));
        return new HomePage(driver);
    }

    private List<WebElement> getCartItems() {
        return wait.until(d -> {
            List<WebElement> items = d.findElements(cartItemBy);
            if (items.isEmpty()) {
                return null;
            }
            boolean titlesReady = items.stream()
                    .allMatch(item -> !item.findElement(itemTitleBy).getText().trim().isEmpty());
            return titlesReady ? items : null;
        });
    }

    private WebElement getItem(String productTitle) {
        By itemBy = By.xpath("//div[contains(@class,'float-cart')]//div[@class='shelf-item']"
                + "[.//p[contains(@class,'title') and normalize-space()='" + productTitle + "']]");
        return wait.until(d -> {
            for (WebElement item : d.findElements(itemBy)) {
                if (!item.findElement(By.cssSelector(".shelf-item__price p")).getText().trim().isEmpty()) {
                    return item;
                }
            }
            return null;
        });
    }
}