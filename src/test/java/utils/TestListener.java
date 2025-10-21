package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.*;
import io.qameta.allure.Attachment;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestListener implements ConcurrentEventListener, ITestListener {
    private ExtentReports extent;
    private String currentFeatureName;
    private ExtentTest currentScenario;

    @Override
    public void setEventPublisher(EventPublisher publisher) {
        extent = ExtentReportManager.createInstance();

        publisher.registerHandlerFor(TestCaseStarted.class, this::handleTestCaseStarted);
        publisher.registerHandlerFor(TestStepStarted.class, this::handleTestStepStarted);
        publisher.registerHandlerFor(TestStepFinished.class, this::handleTestStepFinished);
        publisher.registerHandlerFor(TestRunFinished.class, this::handleTestRunFinished);
    }

    private void handleTestCaseStarted(TestCaseStarted event) {
        String featureName = event.getTestCase().getUri().toString();
        featureName = featureName.substring(featureName.lastIndexOf("/") + 1);
        
        if (currentFeatureName == null || !currentFeatureName.equals(featureName)) {
            currentFeatureName = featureName;
            ExtentReportManager.createFeature(featureName);
        }
        
        String scenarioName = event.getTestCase().getName();
        currentScenario = ExtentReportManager.createScenario(currentFeatureName, scenarioName);
    }

    private void handleTestStepStarted(TestStepStarted event) {
        if (event.getTestStep() instanceof PickleStepTestStep) {
            PickleStepTestStep step = (PickleStepTestStep) event.getTestStep();
            currentScenario.info("Starting step: " + step.getStep().getText());
        }
    }

    private void handleTestStepFinished(TestStepFinished event) {
        if (event.getTestStep() instanceof PickleStepTestStep) {
            PickleStepTestStep step = (PickleStepTestStep) event.getTestStep();
            Status status;
            
            switch (event.getResult().getStatus()) {
                case PASSED:
                    status = Status.PASS;
                    break;
                case FAILED:
                    status = Status.FAIL;
                    break;
                case SKIPPED:
                    status = Status.SKIP;
                    break;
                default:
                    status = Status.WARNING;
            }
            
            currentScenario.log(status, "Step: " + step.getStep().getText());
            if (event.getResult().getError() != null) {
                currentScenario.fail("Test failed: " + event.getResult().getError());
            }
        }
    }

    private void handleTestRunFinished(TestRunFinished event) {
        ExtentReportManager.flush();
    }

    @Override
    public void onTestStart(ITestResult result) {
        System.out.println("Test Started: " + result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println("Test Passed: " + result.getName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        System.out.println("Test Failed: " + result.getName());
        Object testClass = result.getInstance();
        WebDriver driver = BrowserFactory.getDriver();
        if (driver != null) {
            saveScreenshot(driver);
            saveTextLog(result.getMethod().getMethodName() + " failed and screenshot taken!");
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println("Test Skipped: " + result.getName());
    }

    @Override
    public void onStart(ITestContext context) {
        System.out.println("Test Suite Started: " + context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        System.out.println("Test Suite Finished: " + context.getName());
    }

    @Attachment(value = "Page Screenshot", type = "image/png")
    private byte[] saveScreenshot(WebDriver driver) {
        return ((TakesScreenshot)driver).getScreenshotAs(OutputType.BYTES);
    }

    @Attachment(value = "Test Failure Log", type = "text/plain")
    private String saveTextLog(String message) {
        return message;
    }
}