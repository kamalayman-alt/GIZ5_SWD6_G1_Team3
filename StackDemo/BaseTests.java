package baseTests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import pages.HomePage;
import pages.SignInPage;

public class BaseTests {
    protected WebDriver driver;
    protected HomePage homePage;
    protected SignInPage signInPage;

    @BeforeClass(alwaysRun = true)
    public void setup() {
        driver = new EdgeDriver();
        driver.manage().window().maximize();
        homePage = new HomePage(driver);
    }

    @BeforeMethod(alwaysRun = true)
    public void goToHomepage() {
        driver.get("https://bstackdemo.com/");
        Assert.assertEquals(driver.getTitle(), "StackDemo", "Title is not correct");
        Assert.assertEquals(driver.getCurrentUrl(), "https://bstackdemo.com/", "URL is not correct");
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
