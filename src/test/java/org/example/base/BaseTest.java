package org.example.base;

import org.example.factory.DriverFactory;
import org.example.utils.ConfigReader;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/**
 * Base test class handling per-test WebDriver initialization and teardown.
 */
public abstract class BaseTest {

    @BeforeMethod(alwaysRun = true)
    @Parameters("browser")
    public void setUp(@Optional String browserParam) {
        DriverFactory.initDriver(resolveBrowser(browserParam));
        DriverFactory.getDriver().get(ConfigReader.getRequired("baseUrl"));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    /**
     * Resolves browser with precedence: JVM {@code -Dbrowser}, TestNG parameter, then {@code config.properties}.
     */
    public static String resolveBrowser(String browserParam) {
        String browser = System.getProperty("browser");
        if (browser != null && !browser.isBlank()) {
            return browser.trim();
        }
        if (browserParam != null && !browserParam.isBlank()) {
            return browserParam.trim();
        }
        return ConfigReader.get("browser", "chrome");
    }
}
