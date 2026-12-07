package org.example.factory;

import org.example.utils.ConfigReader;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;

/**
 * Thread-safe WebDriver factory using {@link ThreadLocal} to support parallel TestNG execution
 * across local browsers and optional Selenium Grid ({@code -DremoteUrl=...}).
 */
public final class DriverFactory {

    private static final Logger log = LoggerFactory.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> TL_DRIVER = new ThreadLocal<>();

    private DriverFactory() {
    }

    /**
     * Initializes a WebDriver instance for the current thread.
     * Supports {@code chrome}, {@code edge}, and {@code firefox}, headless mode via {@code -Dheadless=true},
     * and remote execution via {@code -DremoteUrl=http://host:4444/wd/hub}.
     */
    public static void initDriver(String browser) {
        String targetBrowser = (browser == null || browser.isBlank()) ? "chrome" : browser.trim().toLowerCase();
        boolean headless = ConfigReader.getBoolean("headless", false);
        int pageLoadTimeout = ConfigReader.getInt("pageLoadTimeout", 30);
        String remoteUrl = ConfigReader.get("remoteUrl", "");

        log.info("Initializing {} driver (headless={}, remote={}) on thread {}",
                targetBrowser, headless, !remoteUrl.isBlank(), Thread.currentThread().getId());

        WebDriver driver = createDriver(targetBrowser, headless, remoteUrl);

        // Keep implicit wait at 0 so explicit WebDriverWait durations remain deterministic.
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeout));
        if (!headless) {
            driver.manage().window().maximize();
        }

        TL_DRIVER.set(driver);
    }

    private static WebDriver createDriver(String browser, boolean headless, String remoteUrl) {
        MutableCapabilities options = switch (browser) {
            case "edge" -> buildEdgeOptions(headless);
            case "firefox" -> buildFirefoxOptions(headless);
            case "chrome" -> buildChromeOptions(headless);
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        };

        if (!remoteUrl.isBlank()) {
            try {
                return new RemoteWebDriver(URI.create(remoteUrl).toURL(), options);
            } catch (MalformedURLException e) {
                throw new IllegalArgumentException("Invalid remoteUrl: " + remoteUrl, e);
            }
        }

        return switch (browser) {
            case "edge" -> new EdgeDriver((EdgeOptions) options);
            case "firefox" -> new FirefoxDriver((FirefoxOptions) options);
            case "chrome" -> new ChromeDriver((ChromeOptions) options);
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        };
    }

    private static ChromeOptions buildChromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--incognito");
        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080", "--no-sandbox", "--disable-dev-shm-usage");
        }
        return options;
    }

    private static EdgeOptions buildEdgeOptions(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        options.addArguments("--inprivate");
        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080", "--no-sandbox", "--disable-dev-shm-usage");
        }
        return options;
    }

    private static FirefoxOptions buildFirefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        options.addArguments("-private");
        if (headless) {
            options.addArguments("-headless", "--width=1920", "--height=1080");
        }
        return options;
    }

    /**
     * Returns the WebDriver instance bound to the current thread.
     */
    public static WebDriver getDriver() {
        return TL_DRIVER.get();
    }

    /**
     * Quits the WebDriver instance and always clears the {@link ThreadLocal} reference.
     */
    public static void quitDriver() {
        WebDriver driver = TL_DRIVER.get();
        if (driver != null) {
            log.info("Quitting driver on thread {}", Thread.currentThread().getId());
            try {
                driver.quit();
            } finally {
                TL_DRIVER.remove();
            }
        }
    }
}
