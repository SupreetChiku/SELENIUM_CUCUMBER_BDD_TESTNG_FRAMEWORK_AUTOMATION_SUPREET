package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.CacheLookup;
import java.util.List;

public class HomePage extends BasePage {
    @FindBy(id = "nav-link-accountList")
    @CacheLookup
    private WebElement signInLink;

    @FindBy(id = "twotabsearchtextbox")
    @CacheLookup
    private WebElement searchBox;

    @FindBy(id = "nav-search-submit-button")
    @CacheLookup
    private WebElement searchButton;

    @FindBy(css = ".s-result-item")
    private List<WebElement> searchResults;

    @FindBy(id = "low-price")
    private WebElement minPriceInput;

    @FindBy(id = "high-price")
    private WebElement maxPriceInput;

    @FindBy(css = "[aria-label='Go']")
    private WebElement priceFilterGoButton;

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void navigateToHomePage() {
        logger.info("Navigating to Amazon homepage");
        driver.get("https://www.amazon.in");
        waitForPageLoad();
        logger.info("Homepage loaded successfully");
    }

    public void clickSignIn() {
        logger.info("Clicking sign in link");
        waitForElementToBeClickable(signInLink);
        click(signInLink);
    }

    public void searchProduct(String productName) {
        logger.info("Searching for product: {}", productName);
        waitForElementToBeVisible(searchBox);
        sendKeys(searchBox, productName);
    }

    public void clickSearchButton() {
        logger.info("Clicking search button");
        click(searchButton);
        waitForPageLoad();
    }

    public boolean areSearchResultsDisplayed() {
        logger.info("Checking if search results are displayed");
        try {
            return !searchResults.isEmpty() && searchResults.get(0).isDisplayed();
        } catch (Exception e) {
            logger.warn("No search results found", e);
            return false;
        }
    }

    public void applyPriceFilter(String minPrice, String maxPrice) {
        logger.info("Applying price filter: {} - {}", minPrice, maxPrice);
        sendKeys(minPriceInput, minPrice);
        sendKeys(maxPriceInput, maxPrice);
        click(priceFilterGoButton);
        waitForPageLoad();
    }
}