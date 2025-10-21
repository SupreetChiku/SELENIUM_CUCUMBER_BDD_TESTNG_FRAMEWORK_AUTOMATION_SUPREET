package utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ConfigReader {
    private static final Logger logger = LogManager.getLogger(ConfigReader.class);
    private static Properties properties;
    private static final String CONFIG_FILE = "src/test/resources/config.properties";

    static {
        try {
            properties = new Properties();
            FileInputStream fis = new FileInputStream(CONFIG_FILE);
            properties.load(fis);
            fis.close();
            logger.info("Configuration file loaded successfully");
        } catch (IOException e) {
            logger.error("Error loading configuration file: " + e.getMessage());
            throw new RuntimeException("Failed to load config.properties file");
        }
    }

    public static String getProperty(String key) {
        // First check system properties (Jenkins parameters)
        String value = System.getProperty(key);
        if (value == null) {
            // If not found in system properties, check config file
            value = properties.getProperty(key);
        }
        if (value == null) {
            logger.warn("Property '{}' not found in configuration file or system properties", key);
        }
        return value;
    }

    public static String getBrowser() {
        return getProperty("browser");
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(getProperty("headless"));
    }

    public static String getEnvironment() {
        return getProperty("env");
    }

    public static String getBaseUrl() {
        String env = getEnvironment();
        String urlKey = env + ".app.url";
        return getProperty(urlKey);
    }

    public static int getThreadCount() {
        String threadCount = getProperty("thread.count");
        return Integer.parseInt(threadCount != null ? threadCount : "1");
    }

    public static int getImplicitWait() {
        String wait = getProperty("implicit.wait");
        return Integer.parseInt(wait != null ? wait : "10");
    }
}