package org.example.pages;

import org.example.factory.DriverFactory;
import org.example.utils.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Base class for all Page Objects, encapsulating explicit waits and common UI interactions.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage() {
        this.driver = Objects.requireNonNull(
                DriverFactory.getDriver(),
                "WebDriver is not initialized for the current thread. Call DriverFactory.initDriver() first."
        );
        int timeout = ConfigReader.getInt("timeout", 10);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
    }

    protected WebElement waitForVisibility(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected List<WebElement> waitForAllVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    protected boolean waitForInvisibility(By locator) {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    protected boolean waitForUrlContains(String fragment) {
        return wait.until(ExpectedConditions.urlContains(fragment));
    }

    protected List<WebElement> findElements(By locator) {
        return driver.findElements(locator);
    }

    protected List<String> getTexts(By locator) {
        try {
            return findElements(locator).stream()
                    .map(el -> el.getText().trim())
                    .toList();
        } catch (StaleElementReferenceException e) {
            return findElements(locator).stream()
                    .map(el -> el.getText().trim())
                    .toList();
        }
    }

    protected boolean isElementPresent(By locator) {
        return !findElements(locator).isEmpty();
    }

    protected void type(By locator, String text) {
        WebElement element = waitForVisibility(locator);
        element.clear();
        element.sendKeys(text == null ? "" : text);
    }

    protected void click(By locator) {
        try {
            WebElement element = waitForClickable(locator);
            scrollIntoView(element);
            element.click();
        } catch (StaleElementReferenceException | ElementClickInterceptedException e) {
            WebElement element = waitForClickable(locator);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    protected void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
    }

    protected void selectByVisibleText(By locator, String visibleText) {
        WebElement dropdown = waitForVisibility(locator);
        new Select(dropdown).selectByVisibleText(visibleText);
    }

    protected String getText(By locator) {
        return waitForVisibility(locator).getText().trim();
    }

    protected String getAttribute(By locator, String attribute) {
        return waitForVisibility(locator).getAttribute(attribute);
    }

    protected boolean isDisplayed(By locator) {
        try {
            return waitForVisibility(locator).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Converts a SauceDemo product name into its {@code data-test} attribute slug.
     */
    protected static String toSlug(String productName) {
        return Objects.requireNonNull(productName, "productName must not be null")
                .trim()
                .toLowerCase(Locale.ROOT)
                .replace(" ", "-");
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
