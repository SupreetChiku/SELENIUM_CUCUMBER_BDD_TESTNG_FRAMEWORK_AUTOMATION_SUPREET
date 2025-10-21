package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class ExtentReportManager {
    private static ExtentReports extent;
    private static Map<String, ExtentTest> featureMap = new HashMap<>();
    private static Map<String, ExtentTest> scenarioMap = new HashMap<>();

    public static ExtentReports createInstance() {
        String reportPath = System.getProperty("user.dir") + "/test-output/ExtentReport.html";
        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
        
        sparkReporter.config().setDocumentTitle("Automation Test Results");
        sparkReporter.config().setReportName("Test Results");
        sparkReporter.config().setTheme(Theme.STANDARD);
        sparkReporter.config().setEncoding("utf-8");
        
        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);
        extent.setSystemInfo("Organization", "Your Organization");
        extent.setSystemInfo("Browser", "Chrome");
        extent.setSystemInfo("Environment", "QA");
        
        createReportFolder();
        
        return extent;
    }
    
    public static void createReportFolder() {
        File reportDir = new File(System.getProperty("user.dir") + "/test-output");
        if (!reportDir.exists()) {
            reportDir.mkdirs();
        }
    }
    
    public static synchronized ExtentTest createFeature(String featureName) {
        ExtentTest feature = extent.createTest(featureName);
        featureMap.put(featureName, feature);
        return feature;
    }
    
    public static synchronized ExtentTest createScenario(String featureName, String scenarioName) {
        ExtentTest feature = featureMap.get(featureName);
        ExtentTest scenario = feature.createNode(scenarioName);
        scenarioMap.put(scenarioName, scenario);
        return scenario;
    }
    
    public static synchronized ExtentTest getTest(String scenarioName) {
        return scenarioMap.get(scenarioName);
    }
    
    public static void flush() {
        if (extent != null) {
            extent.flush();
        }
    }
}