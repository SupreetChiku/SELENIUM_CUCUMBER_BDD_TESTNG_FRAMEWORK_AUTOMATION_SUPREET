package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.pagefactory.AjaxElementLocatorFactory;
import java.time.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;
    protected static final Logger logger = LogManager.getLogger(BasePage.class);
    private static final int TIMEOUT = 20;
    private static final int POLLING = 100;
    private static final int PAGE_LOAD_TIMEOUT = 30;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT), Duration.ofMillis(POLLING));
        // Initialize elements with AjaxElementLocatorFactory for better dynamic element handling
        PageFactory.initElements(new AjaxElementLocatorFactory(driver, TIMEOUT), this);
    }

    protected void waitForPageLoad() {
        try {
            wait.withTimeout(Duration.ofSeconds(PAGE_LOAD_TIMEOUT))
                .until(webDriver -> ((JavascriptExecutor) webDriver)
                    .executeScript("return document.readyState").equals("complete"));
            
            // Additional wait for dynamic content
            try {
                wait.until(webDriver -> ((JavascriptExecutor) webDriver)
                    .executeScript("return jQuery.active == 0"));
            } catch (Exception ignored) {
                // jQuery might not be present, ignore
            }
        } catch (TimeoutException e) {
            logger.warn("Page load wait timed out, continuing anyway", e);
        }
    }

    protected void waitForElementToBeVisible(WebElement element) {
        try {
            wait.until(ExpectedConditions.visibilityOf(element));
        } catch (TimeoutException e) {
            // Try scrolling into view before giving up
            try {
                scrollIntoView(element);
                wait.until(ExpectedConditions.visibilityOf(element));
            } catch (Exception scrollError) {
                logger.error("Element is not visible even after scroll: " + element, e);
                throw e;
            }
        }
    }

    protected void waitForElementToBeClickable(WebElement element) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(element));
        } catch (TimeoutException e) {
            // Try scrolling into view before giving up
            try {
                scrollIntoView(element);
                wait.until(ExpectedConditions.elementToBeClickable(element));
            } catch (Exception scrollError) {
                logger.error("Element is not clickable even after scroll: " + element, e);
                throw e;
            }
        }
    }

    protected void click(WebElement element) {
        try {
            waitForElementToBeClickable(element);
            scrollIntoView(element);
            element.click();
        } catch (ElementClickInterceptedException e) {
            logger.warn("Element click was intercepted, trying JavaScript click", e);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        } catch (Exception e) {
            logger.error("Failed to click element: " + element, e);
            throw e;
        }
    }

    protected void sendKeys(WebElement element, String text) {
        try {
            waitForElementToBeVisible(element);
            element.clear();
            element.sendKeys(text);
        } catch (Exception e) {
            logger.error("Failed to send keys to element: " + element, e);
            throw e;
        }
    }

    protected void scrollIntoView(WebElement element) {
        try {
            ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", 
                element
            );
            // Small pause for smooth scrolling and dynamic content to load
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            logger.warn("Failed to scroll element into view: " + element, e);
        }
    }

    protected boolean isElementDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    protected void refreshPage() {
        logger.info("Refreshing page");
        driver.navigate().refresh();
        waitForPageLoad();
    }

    protected void clearBrowserData() {
        try {
            driver.manage().deleteAllCookies();
            ((JavascriptExecutor) driver).executeScript("window.sessionStorage.clear();");
            ((JavascriptExecutor) driver).executeScript("window.localStorage.clear();");
            logger.info("Browser data cleared successfully");
        } catch (Exception e) {
            logger.warn("Failed to clear browser data", e);
        }
    }
}