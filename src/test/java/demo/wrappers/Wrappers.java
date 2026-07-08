package demo.wrappers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class Wrappers {
    /*
     * Write your selenium wrappers here
     */

    // Click an element safely, with wait for clickability
    public static void clickElement(WebDriver driver, By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        element.click();
    }

    // Overload: click an already-found WebElement (use immediately, don't store/reuse)
    public static void clickElement(WebDriver driver, WebElement element) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        wait.until(ExpectedConditions.elementToBeClickable(element));
        element.click();
    }

    // Send text to an input field
    public static void enterText(WebDriver driver, By locator, String text) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        element.clear();
        element.sendKeys(text);
    }

    // Press ENTER key on a located element (useful for search boxes)
    public static void pressEnter(WebDriver driver, By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        element.sendKeys(Keys.ENTER);
    }

    // Get text safely from a single element
    public static String getText(WebDriver driver, By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        return element.getText().trim();
    }

    // Get list of elements matching a locator, waiting for visibility
    public static List<WebElement> getElements(WebDriver driver, By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    // Handle Flipkart-style login popup dismissal via ESC key
    public static void closeLoginPopupIfPresent(WebDriver driver, By popupLocator) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.presenceOfElementLocated(popupLocator));
            driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
            System.out.println("Login popup dismissed");
        } catch (Exception e) {
            System.out.println("Login popup didn't appear: " + e.getMessage());
        }
    }

    // Wait for URL to contain a specific string (e.g. after search navigation)
    public static void waitForUrlContains(WebDriver driver, String partialUrl) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        wait.until(ExpectedConditions.urlContains(partialUrl));
    }

    // Parse a rating string safely, returns 0.0 if unparsable
    public static double parseRating(String ratingText) {
        try {
            String cleaned = ratingText.replaceAll("[^0-9.]", "");
            if (!cleaned.isEmpty()) {
                return Double.parseDouble(cleaned);
            }
        } catch (NumberFormatException e) {
            System.out.println("Unable to parse rating: " + ratingText);
        }
        return 0.0;
    }

    public static void filterByRating(WebDriver driver, String minStars) {
    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    By locator = By.xpath("//div[contains(@title,'" + minStars + "') and contains(@title,'above')]");
    WebElement filterOption = wait.until(ExpectedConditions.elementToBeClickable(locator));
    filterOption.click();
    System.out.println(minStars + "★ & above filter applied");
}

public static void printTop5ByReviewCount(WebDriver driver) {
    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

    List<WebElement> cards = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
            By.xpath("//div[contains(@class,'RGLWAk')]")));

    // store title + review count together so we don't lose the pairing
    List<Map.Entry<String, Integer>> productReviews = new ArrayList<>();

    for (WebElement card : cards) {
        try {
            String title = card.findElement(By.xpath("//a[contains(@class,'pIpigb')]")).getText().trim();
            
            String reviewText = card.findElement(By.xpath(".//span[contains(@class,'PvbNMB')]")).getText();

            // reviewText looks like "(801)" or "(1,098)" — strip everything except digits
            String cleaned = reviewText.replaceAll("[^0-9]", "");
            if (!cleaned.isEmpty()) {
                int reviewCount = Integer.parseInt(cleaned);
                productReviews.add(Map.entry(title, reviewCount));
                System.out.println("Review count: " + reviewCount);
            }
        } catch (NoSuchElementException e) {
            // product has no review count shown, skip
        } catch (NumberFormatException e) {
            System.out.println("Could not parse review count");
        }
    }

    // sort descending by review count, take top 5
    productReviews.sort((a, b) -> b.getValue() - a.getValue());

    
    productReviews.stream()
            .limit(5)
            .forEach(entry -> System.out.println(entry.getKey() + " - " + entry.getValue() + " reviews"));
            
}

}




