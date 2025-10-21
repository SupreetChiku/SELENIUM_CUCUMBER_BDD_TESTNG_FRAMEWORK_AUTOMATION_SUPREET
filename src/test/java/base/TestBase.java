package base;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import utils.BrowserFactory;
import utils.WebDriverHelper;
import utils.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TestBase {
    private static final Logger logger = LogManager.getLogger(TestBase.class);

    @Before("@ui")
    public void setUp(Scenario scenario) {
        logger.info("Starting test execution for scenario '{}'", scenario.getName());
        
        // Set up Chrome options for clean session
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-cache");
        options.addArguments("--disable-application-cache");
        options.addArguments("--disk-cache-size=0");
        options.addArguments("--disable-notifications");
        
        // Initialize the WebDriver with options
        WebDriver driver = BrowserFactory.getDriver(options);
        WebDriverHelper.setDriver(driver);
        
        // Delete all cookies at the start of each scenario
        driver.manage().deleteAllCookies();
        logger.info("Browser cache and cookies cleared");
        
        // Maximize window
        driver.manage().window().maximize();
        logger.info("Browser window maximized");
        
        String baseUrl = ConfigReader.getBaseUrl();
        if (baseUrl != null && !baseUrl.isEmpty()) {
            driver.get(baseUrl);
            logger.info("Navigated to base URL: {}", baseUrl);
        }
    }

    @After("@ui")
    public void tearDown(Scenario scenario) {
        logger.info("Completing test execution for scenario '{}'", scenario.getName());
        WebDriver driver = BrowserFactory.getDriver();
        
        if (scenario.isFailed() && driver != null) {
            logger.info("Scenario failed, capturing screenshot");
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            scenario.attach(screenshot, "image/png", "Screenshot on failure");
        }
        
        if (driver != null) {
            driver.manage().deleteAllCookies();
            BrowserFactory.quitDriver();
            logger.info("Browser session ended and cookies cleared");
        }
    }
}