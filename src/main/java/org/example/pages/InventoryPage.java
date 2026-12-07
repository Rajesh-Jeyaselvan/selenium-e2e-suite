package org.example.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object for the SauceDemo products/inventory page.
 */
public class InventoryPage extends BasePage {

    public enum SortOption {
        NAME_ASC("Name (A to Z)"),
        NAME_DESC("Name (Z to A)"),
        PRICE_ASC("Price (low to high)"),
        PRICE_DESC("Price (high to low)");

        private final String visibleText;

        SortOption(String visibleText) {
            this.visibleText = visibleText;
        }

        public String getVisibleText() {
            return visibleText;
        }
    }

    private final By pageTitle = By.cssSelector("[data-test='title']");
    private final By inventoryItems = By.cssSelector(".inventory_item");
    private final By itemNames = By.cssSelector(".inventory_item_name");
    private final By sortDropdown = By.cssSelector("[data-test='product-sort-container']");
    private final By itemPrices = By.cssSelector(".inventory_item_price");
    private final By cartLink = By.cssSelector("[data-test='shopping-cart-link']");
    private final By cartBadge = By.cssSelector("[data-test='shopping-cart-badge']");
    private final By menuButton = By.id("react-burger-menu-btn");
    private final By closeMenuButton = By.id("react-burger-cross-btn");
    private final By logoutLink = By.id("logout_sidebar_link");
    private final By resetAppStateLink = By.id("reset_sidebar_link");

    public boolean isPageLoaded() {
        return isDisplayed(pageTitle) && "Products".equals(getText(pageTitle));
    }

    public int getProductCount() {
        return waitForAllVisible(inventoryItems).size();
    }

    @Step("Sort products by '{option.visibleText}'")
    public InventoryPage sortBy(SortOption option) {
        selectByVisibleText(sortDropdown, option.getVisibleText());
        return this;
    }

    @Step("Sort products by '{optionText}'")
    public InventoryPage sortBy(String optionText) {
        selectByVisibleText(sortDropdown, optionText);
        return this;
    }

    public List<String> getProductNames() {
        return waitForAllVisible(itemNames).stream()
                .map(el -> el.getText().trim())
                .toList();
    }

    public List<Double> getProductPrices() {
        return waitForAllVisible(itemPrices).stream()
                .map(WebElement::getText)
                .map(price -> Double.parseDouble(price.replace("$", "").trim()))
                .toList();
    }

    @Step("Add product '{productName}' to cart")
    public InventoryPage addProductToCart(String productName) {
        click(By.cssSelector("[data-test='add-to-cart-" + toSlug(productName) + "']"));
        return this;
    }

    @Step("Remove product '{productName}' from cart")
    public InventoryPage removeProductFromCart(String productName) {
        click(By.cssSelector("[data-test='remove-" + toSlug(productName) + "']"));
        return this;
    }

    @Step("Open product details for '{productName}'")
    public ProductDetailsPage openProductDetails(String productName) {
        By productTitleLink = By.xpath("//div[contains(@class,'inventory_item_name') and normalize-space()='" + productName + "']");
        click(productTitleLink);
        waitForUrlContains("inventory-item.html");
        return new ProductDetailsPage();
    }

    public int getCartBadgeCount() {
        List<WebElement> badges = findElements(cartBadge);
        return badges.isEmpty() ? 0 : Integer.parseInt(badges.get(0).getText().trim());
    }

    @Step("Open shopping cart")
    public CartPage openCart() {
        click(cartLink);
        waitForUrlContains("cart.html");
        return new CartPage();
    }

    @Step("Reset app state from sidebar menu")
    public InventoryPage resetAppState() {
        click(menuButton);
        click(resetAppStateLink);
        click(closeMenuButton);
        return this;
    }

    @Step("Log out via sidebar menu")
    public LoginPage logout() {
        click(menuButton);
        waitForVisibility(logoutLink);
        click(logoutLink);
        return new LoginPage();
    }
}
