package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.CacheLookup;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.time.Duration;

public class LoginPage extends BasePage {
    
    @FindBy(css = "#nav-link-accountList")
    private WebElement accountLink;

    @FindBy(id = "nav-link-accountList-nav-line-1")
    private WebElement accountLinkAlt;

    @FindBy(css = "#ap_email")
    private WebElement emailInput;

    @FindBy(css = "#continue")
    private WebElement continueButton;

    @FindBy(css = "#ap_password")
    private WebElement passwordInput;

    @FindBy(css = "#signInSubmit")
    private WebElement signInSubmitButton;

    @FindBy(css = ".a-alert-heading")
    private WebElement errorMessage;

    private static final int LOGIN_TIMEOUT = 20;

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToLoginPage() {
        logger.info("Navigating to login page");
        try {
            // Try direct navigation first
            driver.get("https://www.amazon.in/ap/signin");
            waitForPageLoad();
            
            if (!isElementDisplayed(emailInput)) {
                // If direct navigation didn't work, try UI navigation
                driver.get("https://www.amazon.in");
                waitForPageLoad();
                
                // Try both possible account link variations
                if (isElementDisplayed(accountLink)) {
                    click(accountLink);
                } else if (isElementDisplayed(accountLinkAlt)) {
                    click(accountLinkAlt);
                }
            }
            
            // Wait for login form with shorter timeout
            wait.withTimeout(Duration.ofSeconds(LOGIN_TIMEOUT))
                .until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOf(emailInput),
                    ExpectedConditions.visibilityOf(passwordInput)
                ));
            
            logger.info("Successfully navigated to login page");
        } catch (Exception e) {
            logger.error("Failed to navigate to login page", e);
            throw e;
        }
    }

    public void enterEmail(String email) {
        logger.info("Entering email: {}", email);
        try {
            waitForElementToBeVisible(emailInput);
            sendKeys(emailInput, email);
        } catch (Exception e) {
            logger.warn("Failed to enter email, retrying with refresh");
            refreshPage();
            waitForElementToBeVisible(emailInput);
            sendKeys(emailInput, email);
        }
    }

    public void clickContinue() {
        logger.info("Clicking continue button");
        try {
            waitForElementToBeClickable(continueButton);
            click(continueButton);
            waitForPageLoad();
        } catch (Exception e) {
            logger.error("Failed to click continue button", e);
            throw e;
        }
    }

    public void enterPassword(String password) {
        logger.info("Entering password");
        try {
            waitForElementToBeClickable(passwordInput);
            sendKeys(passwordInput, password);
        } catch (Exception e) {
            logger.error("Failed to enter password", e);
            throw e;
        }
    }

    public void clickSignInSubmit() {
        logger.info("Clicking sign in button");
        try {
            waitForElementToBeClickable(signInSubmitButton);
            click(signInSubmitButton);
            waitForPageLoad();
        } catch (Exception e) {
            logger.error("Failed to click sign in button", e);
            throw e;
        }
    }

    public boolean isErrorMessageDisplayed() {
        logger.info("Checking for error message");
        try {
            return wait.withTimeout(Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOf(errorMessage))
                .isDisplayed();
        } catch (Exception e) {
            logger.warn("Error message not found");
            return false;
        }
    }
}