package com.wealthoms;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.List;

public class UITestsDataTestId {
    private WebDriver driver;
    private WebDriverWait wait;
    private String FRONTEND_URL = System.getenv().getOrDefault("FRONTEND_URL", "http://localhost:3001");

    @BeforeClass
    public void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    @AfterClass
    public void teardown() {
        if (driver != null) driver.quit();
    }

    @Test(priority = 1)
    public void loadAppAndShowInstruments() {
        driver.get(FRONTEND_URL);
        WebElement select = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[data-testid='instrument-select']")));
        List<WebElement> options = select.findElements(By.tagName("option"));
        Assert.assertTrue(options.size() > 0, "No instruments loaded!");
    }

    @Test(priority = 2)
    public void placeMarketOrderAndVerifyExecution() throws InterruptedException {
        driver.get(FRONTEND_URL);

        WebElement instSelect = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("[data-testid='instrument-select']")));
        instSelect.findElements(By.tagName("option")).get(0).click();

        WebElement sideSelect = driver.findElement(By.cssSelector("[data-testid='side-select']"));
        sideSelect.findElement(By.cssSelector("option[value='BUY']")).click();

        WebElement qtyInput = driver.findElement(By.cssSelector("[data-testid='quantity-input']"));
        qtyInput.clear();
        qtyInput.sendKeys("5");

        WebElement typeSelect = driver.findElement(By.cssSelector("[data-testid='type-select']"));
        typeSelect.findElement(By.cssSelector("option[value='MARKET']")).click();

        WebElement submitBtn = driver.findElement(By.cssSelector("[data-testid='submit-order']"));
        submitBtn.click();

        WebElement tbody = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[data-testid='orders-tbody']")));

        boolean executed = false;
        for (int i = 0; i < 20; i++) {
            List<WebElement> rows = tbody.findElements(By.tagName("tr"));
            WebElement lastRow = rows.get(0);
            String status = lastRow.findElements(By.tagName("td")).get(5).getText();
            String price = lastRow.findElements(By.tagName("td")).get(6).getText();
            if (status.equals("EXECUTED")) {
                executed = true;
                Assert.assertNotEquals(price, "-", "Executed order must have a price!");
                break;
            }
            Thread.sleep(1000);
        }
        Assert.assertTrue(executed, "Order did not reach EXECUTED status in time!");
    }
}
