package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.logging.Level;


// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases {
    ChromeDriver driver;

    /*
     * TODO: Write your tests here with testng @Test annotation. 
     * Follow `testCase01` `testCase02`... format or what is provided in instructions
     */

     
    /*
     * Do not change the provided methods unless necessary, they will help in automation and assessment
     */
    @BeforeTest
    public void startBrowser()
    {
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

        driver.manage().window().maximize();

    }

    @AfterTest
    public void endTest()
    {
        driver.close();
        driver.quit();

    }

    @Test(description = "TestCase01-Look for high rated Washing Machines", priority = 1, enabled = true)
    public void testCase01() throws InterruptedException {
               // Open Flipkart
        driver.get("https://www.flipkart.com");
        System.out.println("Flipkart opened successfully");

        // Close login popup if it appears
        Wrappers.closeLoginPopupIfPresent(driver, By.xpath("//div[contains(@class,'q7ywiQ')]//span[contains(@class,'b3wTlE')]"));

        // Search for "Washing Machine"
        Wrappers.enterText(driver, By.name("q"), "Washing Machine");
        Wrappers.pressEnter(driver, By.name("q"));
        System.out.println("Searched for Washing Machine");

        // Wait for results page to load
        Wrappers.waitForUrlContains(driver, "search");

        // Sort by Popularity
        try {
            Wrappers.clickElement(driver, By.xpath("//div[contains(@class,'s6YJlm')]//div[contains(text(),'Popularity')]"));
            System.out.println("Sorted by Popularity");
        } catch (Exception e) {
            System.out.println("Sort by Popularity option not found: " + e.getMessage());
        }

        Thread.sleep(2000); // stopgap until sorted results settle; replace with explicit wait once locator confirmed

        // Locate product cards
        List<WebElement> cards = driver.findElements(By.xpath("//div[contains(@class,'col col-7-12')]"));
        System.out.println("Total product cards found: " + cards.size());

        int countLowRated = 0;

        for (WebElement card : cards) {
            try {
                WebElement ratingEl = card.findElement(By.xpath("//span[contains(@class,'CjyrHS')]//div[contains(@class,'MKiFS6')]"));
                double rating = Wrappers.parseRating(ratingEl.getText());
                if (rating > 0.0 && rating <= 4.0) {
                    countLowRated++;
                }
            } catch (NoSuchElementException e) {
                // product has no rating displayed, skip
            }
        }

        System.out.println("Count of items with rating <= 4.0: " + countLowRated);

    }

    @Test(description = "TestCase02-Search iPhone, print the Titles and discount % of items", priority = 2, enabled = true)
    public void testCase02() throws InterruptedException {
        // Open Flipkart
        driver.get("https://www.flipkart.com");
        System.out.println("Flipkart opened successfully");

        // Close login popup if it appears
        Wrappers.closeLoginPopupIfPresent(driver, By.xpath("//div[contains(@class,'q7ywiQ')]//span[contains(@class,'b3wTlE')]"));

        // Search for "iPhone"
        Wrappers.enterText(driver, By.name("q"), "iPhone");
        Wrappers.pressEnter(driver, By.name("q"));
        System.out.println("Searched for iPhone");

        // Wait for results page to load
        Wrappers.waitForUrlContains(driver, "search");

        Thread.sleep(2000); 

        // Locate product cards
        List<WebElement> cards = driver.findElements(By.xpath("//div[contains(@class,'col col-7-12')]"));
        System.out.println("Total product cards found: " + cards.size());

        for (WebElement card : cards) {
            try {
                String title = card.findElement(By.xpath(".//div[contains(@class,'RG5Slk')]")).getText();
                String discount = card.findElement(By.xpath("//div[contains(@class,'col col-5-12 mao5dl')]//div[contains(@class,'HQe8jr')]")).getText();
                System.out.println("Title: " + title + ", Discount: " + discount);
            } catch (NoSuchElementException e) {
                // product has no title or discount displayed, skip
            }
        }
    }

    @Test(description = "TestCase03-Search coffee mug", priority = 3, enabled = true)
    public void testCase03() throws InterruptedException {
        // Placeholder for TestCase03
        // Open Flipkart
        driver.get("https://www.flipkart.com");
        System.out.println("Flipkart opened successfully");

        // Close login popup if it appears
        Wrappers.closeLoginPopupIfPresent(driver, By.xpath("//div[contains(@class,'q7ywiQ')]//span[contains(@class,'b3wTlE')]"));

        // Search for "iPhone"
        Wrappers.enterText(driver, By.name("q"), "Coffee Mug");
        Wrappers.pressEnter(driver, By.name("q"));
        System.out.println("Searched for Coffee Mug");

        // Wait for results page to load
        Wrappers.waitForUrlContains(driver, "search");
        Thread.sleep(2000);
        List<WebElement> cards = driver.findElements(By.xpath("//div[contains(@class,'lWX0_T')]"));
        System.out.println("Total product cards found: " + cards.size());

        Wrappers.filterByRating(driver, "4");
        Thread.sleep(2000); // wait for filter to apply
        Wrappers.printTop5ByReviewCount(driver);



    }
    
}
           