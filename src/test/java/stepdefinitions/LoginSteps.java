package stepdefinitions;

import io.cucumber.java.en.*;
import org.testng.Assert;
import pages.LoginPage;
import utils.BrowserFactory;
import io.qameta.allure.Step;

public class LoginSteps {
    private LoginPage loginPage;

    @Given("I am on the login page")
    public void iAmOnTheLoginPage() {
        loginPage = new LoginPage(BrowserFactory.getDriver());
        BrowserFactory.getDriver().get("https://www.amazon.in");
    }

    @When("I click on sign in")
    public void iClickOnSignIn() {
        loginPage.navigateToLoginPage();
    }

    @When("I enter email {string}")
    public void iEnterEmail(String email) {
        loginPage.enterEmail(email);
    }

    @When("I enter password {string}")
    public void iEnterPassword(String password) {
        loginPage.enterPassword(password);
    }

    @When("I click continue")
    public void iClickContinue() {
        loginPage.clickContinue();
    }

    @When("I click sign in submit")
    public void iClickSignInSubmit() {
        loginPage.clickSignInSubmit();
    }

    @Then("I should be logged in")
    public void iShouldBeLoggedIn() {
        Assert.assertTrue(BrowserFactory.getDriver().getCurrentUrl().contains("amazon.in"));
    }

    @Then("I should see login error")
    public void iShouldSeeLoginError() {
        Assert.assertTrue(loginPage.isErrorMessageDisplayed());
    }
}