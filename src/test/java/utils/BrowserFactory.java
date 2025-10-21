package utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.time.Duration;

public class BrowserFactory {
    private static final Logger logger = LogManager.getLogger(BrowserFactory.class);
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();
    private static final int PAGE_LOAD_TIMEOUT = 30;
    private static final int IMPLICIT_WAIT = 10;

    public static WebDriver getDriver(ChromeOptions options) {
        if (driverThreadLocal.get() == null) {
            synchronized (BrowserFactory.class) {
                if (driverThreadLocal.get() == null) {
                    driverThreadLocal.set(createDriver(options));
                }
            }
        }
        return driverThreadLocal.get();
    }

    public static WebDriver getDriver() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        return getDriver(options);
    }

    private static WebDriver createDriver(ChromeOptions options) {
        try {
            WebDriverManager.chromedriver().clearDriverCache().setup();
            
            // Merge with default options
            ChromeOptions mergedOptions = new ChromeOptions();
            mergedOptions.addArguments("--remote-allow-origins=*");
            mergedOptions.addArguments("--no-sandbox");
            mergedOptions.addArguments("--disable-dev-shm-usage");
            mergedOptions.addArguments("--ignore-certificate-errors");
            mergedOptions.merge(options);
            
            WebDriver driver = new ChromeDriver(mergedOptions);
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(IMPLICIT_WAIT));
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(PAGE_LOAD_TIMEOUT));
            
            logger.info("Created new chrome driver instance with options: {}", mergedOptions.asMap());
            return driver;
        } catch (Exception e) {
            logger.error("Failed to create chrome driver instance", e);
            throw e;
        }
    }

    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception e) {
                logger.warn("Error while quitting driver", e);
            } finally {
                driverThreadLocal.remove();
                logger.info("Closed chrome driver instance and cleaned up ThreadLocal");
            }
        }
    }
}