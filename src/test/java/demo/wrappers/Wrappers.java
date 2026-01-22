package demo.wrappers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class Wrappers {
    /*
     * Write your selenium wrappers here
     */
    ChromeDriver driver;
    WebDriverWait wait; 
    public Wrappers(ChromeDriver driver){
        this.driver = driver;
        this.wait = new WebDriverWait(driver,Duration.ofSeconds(10));
    }

    public void navigateToUrl(String url){
        driver.get(url);
    }

    public void enterInput(WebElement element,String searchString){
        element.sendKeys(searchString);
    }

    public void sortBy(String category){
        WebElement sortByCategory = driver.findElement(By.xpath("//div[contains(@class,'WNv7PR')][text()='"+category+"']"));
        sortByCategory.click();
    }

    public int getProductCountOfExpectedRatings(By locator,int expectedRating){
        // List of all rating elements
        List<WebElement> ratings = driver.findElements(locator);
        // Get the number out of the ratings text and add it to the list
        List<Double> resultRatings = new ArrayList<>();
        int count = 0;
        for (WebElement rating : ratings) {
            String ratingOfItem = rating.getText().trim();
            Double ratingNum = Double.parseDouble(ratingOfItem);

            if (ratingNum <= expectedRating) {
                try {
                    resultRatings.add(ratingNum);
                    count++;
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number format: " + e.getMessage());
                }
            }
        }
        if (count <= 0) {
            System.out.println("There is no product having rating less than or equal to "+expectedRating);
            return count;
        } else {
            System.out.println(resultRatings.toString());
            return count;
        }
    }
    public void selectDiscount(int inputDiscount){
        List<WebElement> discounts = driver.findElements(By.xpath("//div[@class='tx4xZf StZidb'][contains(@title,'% or more')]"));
        WebElement discount10 = null;
        WebElement discount20 = null;
        WebElement discount30 = null;
        WebElement discount40 = null;
        WebElement discount50 = null;

        for(WebElement discount:discounts){
            String text = discount.getText();
            if(text.contains("10")){
                discount10 = discount;
            }
            else if(text.contains("20")){
                discount20 = discount;
            }
            else if(text.contains("30")){
                discount30 = discount;
            }
            else if(text.contains("40")){
                discount40 = discount;
            }
            else if(text.contains("50")){
                discount50 = discount;
            }
        }
        
        if(inputDiscount>10 && inputDiscount<=20 && discount10 != null){
            discount10.click();
        }
        else if(inputDiscount>20 && inputDiscount<=30 && discount20 != null){
            discount20.click();
        }
        else if(inputDiscount>30 && inputDiscount<=40 && discount30 != null){
            discount30.click();
        }
        else if(inputDiscount>40 && inputDiscount<=50 && discount40 != null){
            discount40.click();
        }
        else if (discount50 != null){
            discount50.click();
        }
    }

    public void selectRatingCheckbox(int ratingNum) {
        List<WebElement> customerRatingCheckbox = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//div[@class='buvtMR'][contains(text(),'& above')]")));
        for (WebElement rating : customerRatingCheckbox) {
            String ratingsText = rating.getText();
            int ratingInput = Integer.parseInt(ratingsText.replaceAll("\\D", ""));
            if(ratingNum == ratingInput){
                rating.click();
            }
        }
    }

    public Map<Integer, List<Map<String, String>>> getProductReviewsTitlesImageUrls(){
        List<WebElement> products = driver.findElements(By.xpath("//div[@class='RGLWAk']"));
        Map<Integer, List<Map<String, String>>> reviewProductMap = new HashMap<>();     // Map of (Reviews & (list of 'title and image url'))
        for (WebElement product : products) {

            List<WebElement> reviewElements = product.findElements(By.xpath(".//span[@class='PvbNMB']"));   // Get all review elements
            if (reviewElements.isEmpty()) {
                continue; // skip products with no reviews
            }
            String reviewsText = reviewElements.get(0).getText();
            int reviewsNum = Integer.parseInt(reviewsText.replaceAll("\\D", ""));
            String title = product.findElement(By.xpath(".//a[2]")).getText();
            String url = product.findElement(By.xpath(".//a[1]")).getAttribute("href");
            Map<String, String> productDetails = new HashMap<>();
            productDetails.put(title, url);

            reviewProductMap.computeIfAbsent(reviewsNum, k -> new ArrayList<>()).add(productDetails);
        }
        Map<Integer, List<Map<String, String>>> sortedDescMap = new TreeMap<>(Collections.reverseOrder());
        sortedDescMap.putAll(reviewProductMap);
        return sortedDescMap;
    }
}
