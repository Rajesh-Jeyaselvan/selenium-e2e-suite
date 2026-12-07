package org.example.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;

import java.util.List;

/**
 * Page Object for the SauceDemo shopping cart page.
 */
public class CartPage extends BasePage {

    private final By cartItems = By.cssSelector(".cart_item");
    private final By itemNames = By.cssSelector(".inventory_item_name");
    private final By checkoutButton = By.id("checkout");
    private final By continueShoppingButton = By.id("continue-shopping");

    public int getCartItemCount() {
        return findElements(cartItems).size();
    }

    public List<String> getCartItemNames() {
        return getTexts(itemNames);
    }

    public boolean isProductInCart(String productName) {
        return getCartItemNames().contains(productName);
    }

    @Step("Remove product '{productName}' from cart")
    public CartPage removeProduct(String productName) {
        By removeButton = By.cssSelector("[data-test='remove-" + toSlug(productName) + "']");
        click(removeButton);
        waitForInvisibility(removeButton);
        return this;
    }

    @Step("Continue shopping from cart")
    public InventoryPage continueShopping() {
        click(continueShoppingButton);
        waitForUrlContains("inventory.html");
        return new InventoryPage();
    }

    @Step("Proceed to checkout")
    public CheckoutPage proceedToCheckout() {
        click(checkoutButton);
        waitForUrlContains("checkout-step-one.html");
        return new CheckoutPage();
    }
}
