package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class CheckoutPage {
    WebDriver driver;
    WebDriverWait wait;

    By firstNameBy = By.id("firstNameInput");
    By lastNameBy = By.id("lastNameInput");
    By addressBy = By.id("addressLine1Input");
    By provinceBy = By.id("provinceInput");
    By postalCodeBy = By.id("postCodeInput");
    By submitButtonBy = By.id("checkout-shipping-continue");
    By summaryItemCountBy = By.cssSelector(".layout-cart .cart-section-heading");
    By summaryItemTitleBy = By.cssSelector(".layout-cart .product-title");
    By summaryItemPriceBy = By.cssSelector(".layout-cart .product-price");
    By totalBy = By.cssSelector(".layout-cart .cart-priceItem-value");

    public CheckoutPage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.visibilityOfElementLocated(submitButtonBy));
    }

    public void fillShippingAddress(String firstName, String lastName, String address,
                                    String state, String postalCode) {
        type(firstNameBy, firstName);
        type(lastNameBy, lastName);
        type(addressBy, address);
        type(provinceBy, state);
        type(postalCodeBy, postalCode);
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

    public List<String> getSummaryItemPrices() {
        List<String> prices = new ArrayList<>();
        for (WebElement price : driver.findElements(summaryItemPriceBy)) {
            prices.add(price.getText().trim());
        }
        return prices;
    }

    // Every summary product shows its size first and its quantity second inside ".product-options".
    public List<Integer> getSummaryItemQuantities() {
        wait.until(d -> !d.findElements(summaryItemPriceBy).isEmpty());
        List<Integer> quantities = new ArrayList<>();
        for (WebElement option : driver.findElements(By.cssSelector(
                ".layout-cart .product-options .product-option:last-child"))) {
            quantities.add(Integer.parseInt(option.getText().trim()));
        }
        return quantities;
    }

    public String getTotal() {
        return getText(totalBy);
    }

    public ConfirmationPage submitOrder() {
        wait.until(ExpectedConditions.elementToBeClickable(submitButtonBy)).click();
        return new ConfirmationPage(driver);
    }

    private void type(By fieldBy, String value) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(fieldBy));
        field.clear();
        field.sendKeys(value);
    }

    private String getText(By elementBy) {
        return wait.until(d -> {
            String text = d.findElement(elementBy).getText().trim();
            return text.isEmpty() ? null : text;
        });
    }
}
