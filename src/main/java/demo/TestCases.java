package demo;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import org.apache.hc.core5.util.Asserts;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.UnhandledAlertException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.devtools.Log;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.bonigarcia.wdm.WebDriverManager;

public class TestCases {
    private static RemoteWebDriver driver;
    private WebDriverWait wait;

    public TestCases() throws MalformedURLException {
        System.out.println("Constructor: TestCases");
        WebDriverManager.chromedriver().timeout(120).setup();
        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();
        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);

        DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilities.setCapability(ChromeOptions.CAPABILITY, options);
        driver = new RemoteWebDriver(new URL("http://localhost:8082/wd/hub"), capabilities);

        // Set browser to maximize and wait
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, 30);
    }

    public void endTest() {
        System.out.println("End Test: TestCases");
        if (driver != null) {
            driver.quit();
        }
    }

    public String Search(String keyword) {
        WebElement searchBox = driver.findElement(By.xpath("//input[@placeholder='Search']"));
        searchBox.clear();
        searchBox.sendKeys(keyword, Keys.ENTER);

        WebDriverWait wait = new WebDriverWait(driver, 3);

        // Wait for either results or "No Search is found" message
        try {
            wait.until(ExpectedConditions.or(
                    ExpectedConditions
                            .visibilityOfElementLocated(By.xpath("//p[@class='video-title']")),
                    ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//h2[contains(text(),'No Search is found')]"))));
        } catch (Exception e) {
            System.out.println("Nothing appeared within timeout.");
        }

        // Check for result elements
        List<WebElement> searchResults = driver.findElements(By.xpath("//p[@class='video-title']"));

        if (!searchResults.isEmpty()) {
            System.out.println("Valid results found for keyword: " + keyword);
            for (WebElement sr : searchResults) {
                System.out.println("Title: " + sr.getText());
            }
            return "valid";
        }

        // Check if NO result message is visible
        WebElement noResultMsg = driver.findElement(By.xpath("//div[@class='no-search-txt']"));
        if (noResultMsg.isDisplayed()) {
            System.out.println("No results message displayed for keyword: " + keyword);
            return "invalid";
        }

        return "unknown";
    }



    public void testCase01() {
        System.out.println("Start Test case: testCase01");
        driver.get("https://xflix-qa.vercel.app/");

        driver.getCurrentUrl().contains("xflix");

        System.out.println("End Test case: testCase01");
    }

    public void testCase02() {
        System.out.println("Start Test case: testCase02");

        driver.get("https://xflix-qa.vercel.app/");
        Search("frameworks");
        Search("selenium");

        System.out.println("End Test case: testCase02");
    }


    public void testCase03()
    {
        System.out.println("Start Test case: testCase03");
        driver.get("https://xflix-qa.vercel.app/");
        
        List<String> beforeSort = new ArrayList<>();

        List<WebElement> keywordContent = driver.findElements(By.xpath("//div/p[1]"));

        for(WebElement elemm : keywordContent)
        {
            String eachTitle = elemm.getText();
            beforeSort.add(eachTitle);
        }

        WebElement clickSort = driver.findElement(By.id("sortBySelect"));
        Select select = new Select(clickSort);
        select.selectByVisibleText("Sort By: View Count");

        List<String> afterSort = new ArrayList<>();

        keywordContent = driver.findElements(By.xpath("//div/p[1]"));

        for(WebElement elemm : keywordContent)
        {
            String eachTitle = elemm.getText();
            beforeSort.add(eachTitle);
        }

        if(!beforeSort.equals(afterSort))
        {
            System.out.println(" Testcase03 : Sorted : PASS ");
        }
        else{
            System.out.println(" FAil ");
        }

        System.out.println("End Test case: testCase03");
    }


    public void testcase04() throws InterruptedException {
        System.out.println("Start Test case: testCase04");

        driver.get("https://xflix-qa.vercel.app/");

        WebDriverWait wait = new WebDriverWait(driver, 10);

        // Click Upload button
        WebElement uploadButton = wait.until(ExpectedConditions
                .elementToBeClickable(By.xpath("//button[@class='header-btn btn-upload']")));
        uploadButton.click();

        // Wait for modal to appear
        wait.until(ExpectedConditions
                .visibilityOfElementLocated(By.xpath("//div[@class='modal-content']")));

        // Click submit without filling → expect validation alert
        WebElement uploadFile = driver.findElement(By.xpath("//button[@type='submit']"));
        uploadFile.click();

        // Handle alert
        wait.until(ExpectedConditions.alertIsPresent());
        Alert alert = driver.switchTo().alert();
        System.out.println("Alert Message: " + alert.getText().trim());
        alert.accept();

        // Fill all fields
        WebElement videoLnk = wait.until(ExpectedConditions
                .elementToBeClickable(By.xpath("//input[@placeholder='Video Link']")));
        videoLnk.sendKeys("https://www.youtube.com/embed/ira8vyx8ToM?si=ljD_rZ_F1o8zbppi");

        WebElement thumbnailImage =
                driver.findElement(By.xpath("//input[@placeholder='Thumbnail Image Link']"));
        thumbnailImage.sendKeys("https://youtu.be/6DOLed6xh34?si=oQeou9c-EMLgGrVP");

        WebElement title = driver.findElement(By.xpath("//input[@placeholder='Title']"));
        title.sendKeys("First title to test");

        // Select dropdowns
        Select genre = new Select(driver.findElement(By.id("genre-modal-dropdown")));
        genre.selectByValue("Comedy");

        Select age = new Select(driver.findElement(By.id("age-modal-dropdown")));
        age.selectByValue("16+");

        WebElement date = driver.findElement(By.xpath("//input[@type='date']"));
        date.sendKeys("2005-12-02");

        // Upload video
        WebElement startUpload = wait.until(ExpectedConditions
                .elementToBeClickable(By.xpath("//button[text()='upload video']")));
        startUpload.click();

        Thread.sleep(4000);

        // Wait for modal to close (success)
        /* 
        wait.until(ExpectedConditions
                .invisibilityOfElementLocated(By.xpath("//div[@class='modal-content']")));

        Alert success = driver.switchTo().alert();
        String message = success.getText();
        success.accept();
        */
        driver.switchTo().alert().accept();
        Thread.sleep(3000);

        //System.out.println("Test Case 4 PASSED" );


        System.out.println("End Test case: testCase04");
    }


    public void getbyTitle(String movieTitle) {
        WebElement title = driver.findElement(By.xpath("//p[@class='video-title']"));
        String titleText = title.getText();
        if (titleText.equalsIgnoreCase(movieTitle)) {
            title.click();

        }

    }

    public void testcase05()
    {
        System.out.println("Start Test case: testCase05");
        driver.get("https://xflix-qa.vercel.app/");

        WebElement keywordContents = driver.findElement(By.xpath("//div/p[1]"));
        keywordContents.click();

        WebElement likeBtn = driver.findElement(By.xpath("//button[@class='btn btn-like']"));
        String likesBefore = likeBtn.getText();
        likeBtn.click();

        String currentUrl = driver.getCurrentUrl();

        driver.switchTo().newWindow(WindowType.TAB);
        wait.until(ExpectedConditions.numberOfWindowsToBe(2));

        Set<String> windows = driver.getWindowHandles();
        List<String> windowls = new ArrayList<>(windows);

        driver.switchTo().window(windowls.get(1));
        driver.get(currentUrl);
        likeBtn = driver.findElement(By.xpath("//button[@class='btn btn-like']"));
        String likesAfter = likeBtn.getText();

        if(!likesAfter.equals(likesBefore))
        {
            System.out.println(" Testcase05 : Likes Incremented : PASS ");
        }
        else
        {
            System.out.println(" Testcase05 : FAil ");
        }
        System.out.println("End Test case: testCase05");
    }

}


