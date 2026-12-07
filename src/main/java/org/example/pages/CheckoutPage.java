package org.example.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;

/**
 * Page Object for SauceDemo checkout step one (customer information).
 */
public class CheckoutPage extends BasePage {

    private final By firstNameInput = By.id("first-name");
    private final By lastNameInput = By.id("last-name");
    private final By postalCodeInput = By.id("postal-code");
    private final By continueButton = By.id("continue");
    private final By cancelButton = By.id("cancel");
    private final By errorBanner = By.cssSelector("[data-test='error']");

    @Step("Fill customer info: {firstName} {lastName}, {postalCode}")
    public CheckoutPage fillCustomerInfo(String firstName, String lastName, String postalCode) {
        type(firstNameInput, firstName);
        type(lastNameInput, lastName);
        type(postalCodeInput, postalCode);
        return this;
    }

    @Step("Continue to checkout overview")
    public CheckoutOverviewPage clickContinue() {
        click(continueButton);
        waitForUrlContains("checkout-step-two.html");
        return new CheckoutOverviewPage();
    }

    @Step("Submit customer info expecting validation error")
    public CheckoutPage clickContinueExpectingError() {
        click(continueButton);
        return this;
    }

    @Step("Cancel checkout and return to cart")
    public CartPage clickCancel() {
        click(cancelButton);
        waitForUrlContains("cart.html");
        return new CartPage();
    }

    public String getErrorMessage() {
        return getText(errorBanner);
    }
}
