package org.example.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;

/**
 * Page Object for the SauceDemo product details page.
 */
public class ProductDetailsPage extends BasePage {

    private final By productName = By.cssSelector("[data-test='inventory-item-name']");
    private final By productDescription = By.cssSelector("[data-test='inventory-item-desc']");
    private final By productPrice = By.cssSelector("[data-test='inventory-item-price']");
    private final By addToCartButton = By.cssSelector("[data-test='add-to-cart']");
    private final By removeButton = By.cssSelector("[data-test='remove']");
    private final By backToProductsButton = By.id("back-to-products");

    public String getProductName() {
        return getText(productName);
    }

    public String getProductDescription() {
        return getText(productDescription);
    }

    public double getProductPrice() {
        return Double.parseDouble(getText(productPrice).replace("$", "").trim());
    }

    @Step("Add product to cart from details page")
    public ProductDetailsPage addToCart() {
        click(addToCartButton);
        return this;
    }

    @Step("Remove product from cart on details page")
    public ProductDetailsPage removeFromCart() {
        click(removeButton);
        return this;
    }

    public boolean isRemoveButtonDisplayed() {
        return isDisplayed(removeButton);
    }

    @Step("Navigate back to products")
    public InventoryPage backToProducts() {
        click(backToProductsButton);
        waitForUrlContains("inventory.html");
        return new InventoryPage();
    }
}
