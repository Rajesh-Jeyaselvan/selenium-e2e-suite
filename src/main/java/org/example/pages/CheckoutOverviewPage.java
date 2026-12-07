package org.example.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;

import java.util.List;

/**
 * Page Object for SauceDemo checkout step two (order overview and price summary).
 */
public class CheckoutOverviewPage extends BasePage {

    private final By itemNames = By.cssSelector(".inventory_item_name");
    private final By subtotalLabel = By.cssSelector("[data-test='subtotal-label']");
    private final By taxLabel = By.cssSelector("[data-test='tax-label']");
    private final By totalLabel = By.cssSelector("[data-test='total-label']");
    private final By finishButton = By.id("finish");
    private final By cancelButton = By.id("cancel");

    public List<String> getItemNames() {
        return waitForAllVisible(itemNames).stream()
                .map(el -> el.getText().trim())
                .toList();
    }

    public double getItemSubtotal() {
        return parseAmount(getText(subtotalLabel));
    }

    public double getTax() {
        return parseAmount(getText(taxLabel));
    }

    public double getTotal() {
        return parseAmount(getText(totalLabel));
    }

    @Step("Finish checkout and place order")
    public CheckoutCompletePage clickFinish() {
        click(finishButton);
        waitForUrlContains("checkout-complete.html");
        return new CheckoutCompletePage();
    }

    @Step("Cancel checkout from overview")
    public InventoryPage clickCancel() {
        click(cancelButton);
        waitForUrlContains("inventory.html");
        return new InventoryPage();
    }

    private double parseAmount(String labelText) {
        int dollarIdx = labelText.indexOf('$');
        if (dollarIdx == -1) {
            throw new IllegalStateException("Expected currency amount in label: " + labelText);
        }
        return Double.parseDouble(labelText.substring(dollarIdx + 1).trim());
    }
}
