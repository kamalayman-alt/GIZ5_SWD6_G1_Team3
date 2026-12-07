package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;

public class OrdersPage {
    WebDriver driver;
    WebDriverWait wait;

    By ordersListingBy = By.className("orders-listing");
    By orderBy = By.cssSelector(".orders-listing .order");
    By orderInfoColumnBy = By.cssSelector(".order-info .a-column");
    By orderItemBy = By.cssSelector(".shipment .a-fixed-right-grid-inner");

    public OrdersPage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.visibilityOfElementLocated(ordersListingBy));
        wait.until(d -> !d.findElements(orderBy).isEmpty()
                || d.findElement(ordersListingBy).getText().contains("No orders found"));
    }

    public int getOrdersCount() {
        return driver.findElements(orderBy).size();
    }

    public boolean isEmptyStateDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(ordersListingBy))
                .getText()
                .contains("No orders found");
    }

    public String getOrderPlacedDate(int index) {
        return getOrderInfo(getOrder(index), "Order placed");
    }
    public String getOrderTotal(int index) {
        return getOrderInfo(getOrder(index), "Total");
    }
    public String getDeliveryStatus(int index) {
        WebElement status = getOrder(index)
                .findElement(By.cssSelector(".shipment .shipment-top-row span"));
        return status.getText().trim();
    }

    public int getOrderItemCount(int index) {
        return getOrder(index).findElements(orderItemBy).size();
    }


    private WebElement getOrder(int index) {
        List<WebElement> orders = wait.until(d -> {
            List<WebElement> found = d.findElements(orderBy);
            return found.isEmpty() ? null : found;
        });
        if (index >= orders.size()) {
            throw new IndexOutOfBoundsException("Order index " + index + " is out of range, found " + orders.size() + " orders");
        }
        return orders.get(index);
    }

    private String getOrderInfo(WebElement order, String label) {
        for (WebElement column : order.findElements(orderInfoColumnBy)) {
            if (column.findElement(By.cssSelector(".label")).getText().trim().equalsIgnoreCase(label)) {
                return column.findElement(By.cssSelector(".value")).getText().trim();
            }
        }
        throw new NoSuchElementException("Order info '" + label + "' was not found");
    }
}