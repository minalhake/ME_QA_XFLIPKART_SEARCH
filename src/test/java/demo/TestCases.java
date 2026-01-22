package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.TreeMap;
import java.util.logging.Level;
//import org.openqa.selenium;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases {
    public static ChromeDriver driver = null;
    Wrappers wrapper;

    // WebDriverWait wait = new WebDriverWait(driver,30);
    /*
     * TODO: Write your tests here with testng @Test annotation.
     * Follow `testCase01` `testCase02`... format or what is provided in
     * instructions
     */
    @Test
    public void testCase01() throws InterruptedException {
        wrapper.navigateToUrl("http://www.flipkart.com/");
        WebElement searchBar = driver.findElement(By.xpath("//input[@title='Search for Products, Brands and More']"));

        // Search Washing Machines
        wrapper.enterInput(searchBar, "Washing Machine");
        searchBar.sendKeys(Keys.ENTER);
        
        // Sort products by Popularity
        wrapper.sortBy("Popularity");
        Thread.sleep(5000); 
        System.out.println("Count : " + wrapper.getProductCountOfExpectedRatings(By.xpath("//div[@class='nZIRY7']//div[@class='MKiFS6']"),4));
    }

    @Test
    public void testCase02() throws InterruptedException {
        wrapper.navigateToUrl("http://www.flipkart.com/");
        WebElement searchBar = driver.findElement(By.xpath("//input[@title='Search for Products, Brands and More']"));
        wrapper.enterInput(searchBar, "iPhone");
        searchBar.sendKeys(Keys.ENTER);

        wrapper.selectDiscount(17);
        Thread.sleep(3000);

        List<WebElement> products = driver.findElements(By.xpath("//div[@class='ZFwe0M row']"));
        for (WebElement product : products) {
            String percentageText = product.findElement(By.xpath(".//span[contains(text(),'% off')]")).getText();
            String productTitle = product.findElement(By.xpath(".//div[@class='RG5Slk']")).getText();
            int discountPercent = Integer.parseInt(percentageText.replaceAll("\\D", ""));
            if (discountPercent > 17) {
                System.out.println("Title Of the product : " + productTitle);
                System.out.println("Discount on the product : " + percentageText);
                System.out.println();
            }
        }
    }

    @Test
    public void testCase03() throws InterruptedException {
        wrapper.navigateToUrl("http://www.flipkart.com/");
        WebElement searchBar = driver.findElement(By.xpath("//input[@title='Search for Products, Brands and More']"));
        wrapper.enterInput(searchBar, "Coffee Mug");
        searchBar.sendKeys(Keys.ENTER);
        Thread.sleep(3000);

        wrapper.selectRatingCheckbox(4);
        Thread.sleep(3000);

        Map<Integer, List<Map<String, String>>> finalSortedDescMap = wrapper.getProductReviewsTitlesImageUrls();
        
        int count = 0;
        for (Map.Entry<Integer, List<Map<String, String>>> entry : finalSortedDescMap.entrySet()) {
            for (Map<String, String> productMap : entry.getValue()) {
                for (Map.Entry<String, String> p : productMap.entrySet()) {
                    System.out.println("Reviews : " + entry.getKey());
                    System.out.println("Title   : " + p.getKey());
                    System.out.println("ImageURL: " + p.getValue());
                    System.out.println("-----------------------");
                    count++;
                    if (count >= 5)
                        return;
                }
            }
        }
    }

    /*
     * Do not change the provided methods unless necessary, they will help in
     * automation and assessment
     */
    @BeforeTest(alwaysRun = true)
    public void startBrowser() {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        // NOT NEEDED FOR SELENIUM MANAGER
        // WebDriverManager.chromedriver().timeout(30).setup();

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");

        driver = new ChromeDriver(options);
        wrapper = new Wrappers(driver);
        driver.manage().window().maximize();
    }

    @AfterTest(alwaysRun = true)
    public void endTest() {
        driver.close();
        driver.quit();

    }
}