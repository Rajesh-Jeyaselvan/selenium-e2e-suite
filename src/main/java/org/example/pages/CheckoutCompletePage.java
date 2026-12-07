package org.example.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;

/**
 * Page Object for SauceDemo checkout complete confirmation page.
 */
public class CheckoutCompletePage extends BasePage {

    private final By confirmationHeader = By.cssSelector("[data-test='complete-header']");
    private final By confirmationText = By.cssSelector("[data-test='complete-text']");
    private final By backHomeButton = By.id("back-to-products");

    public String getConfirmationMessage() {
        return getText(confirmationHeader);
    }

    public String getConfirmationDescription() {
        return getText(confirmationText);
    }

    @Step("Return to products home page")
    public InventoryPage backHome() {
        click(backHomeButton);
        waitForUrlContains("inventory.html");
        return new InventoryPage();
    }
}
