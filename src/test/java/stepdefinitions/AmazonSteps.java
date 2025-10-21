package stepdefinitions;

import io.cucumber.java.en.*;
import io.qameta.allure.*;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import pages.HomePage;
import pages.LoginPage;
import utils.BrowserFactory;

@Epic("Amazon E-commerce")
@Feature("UI Tests")
public class AmazonSteps {
    private HomePage homePage;
    private LoginPage loginPage;
    private WebDriver driver;

    public AmazonSteps() {
        this.driver = BrowserFactory.getDriver();
        this.homePage = new HomePage(driver);
        this.loginPage = new LoginPage(driver);
    }

    @Step("Navigate to Amazon homepage")
    @Given("I am on the Amazon homepage")
    public void iAmOnTheAmazonHomepage() {
        homePage.navigateToHomePage();
    }

    @Step("Click Sign in button")
    @When("I click on Sign in button")
    public void iClickOnSignInButton() {
        loginPage.navigateToLoginPage();
    }

    @Step("Enter email: {0}")
    @When("I enter valid email {string}")
    public void iEnterValidEmail(String email) {
        loginPage.enterEmail(email);
    }

    @Step("Click Continue button")
    @When("I click Continue button")
    public void iClickContinueButton() {
        loginPage.clickContinue();
    }

    @Step("Enter password")
    @When("I enter valid password {string}")
    public void iEnterValidPassword(String password) {
        loginPage.enterPassword(password);
    }

    @Step("Click Sign in Submit button")
    @When("I click on Sign in Submit button")
    public void iClickOnSignInSubmitButton() {
        loginPage.clickSignInSubmit();
    }

    @Step("Verify successful login")
    @Then("I should be logged in successfully")
    public void iShouldBeLoggedInSuccessfully() {
        Assert.assertTrue(driver.getCurrentUrl().contains("amazon.in"));
        attachScreenshot("Login Success");
    }

    @Step("Search for: {0}")
    @When("I enter {string} in the search box")
    public void iEnterInTheSearchBox(String searchTerm) {
        homePage.searchProduct(searchTerm);
    }

    @Step("Click search button")
    @When("I click on the search button")
    public void iClickOnTheSearchButton() {
        homePage.clickSearchButton();
    }

    @Step("Verify search results for: {0}")
    @Then("I should see search results for {string}")
    public void iShouldSeeSearchResultsFor(String searchTerm) {
        Assert.assertTrue(homePage.areSearchResultsDisplayed());
        attachScreenshot("Search Results");
    }

    @And("I enter invalid email {string}")
    public void iEnterInvalidEmail(String email) {
        loginPage.enterEmail(email);
    }

    @Then("I should see an error message")
    public void iShouldSeeAnErrorMessage() {
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "Error message is not displayed");
    }

    @Attachment(value = "{attachmentName}", type = "image/png")
    private byte[] attachScreenshot(String attachmentName) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }
}