package org.example.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.example.base.BaseTest;
import org.example.pages.CartPage;
import org.example.pages.InventoryPage;
import org.example.pages.LoginPage;
import org.example.testdata.TestData;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Shopping cart add/remove and navigation tests on SauceDemo.
 */
@Epic("SauceDemo E2E")
@Feature("Shopping Cart")
public class CartTest extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "Verify adding and removing products updates cart badge and cart items")
    @Story("Add and Remove Cart Items")
    @Severity(SeverityLevel.CRITICAL)
    public void addAndRemoveProductsFromCart() {
        InventoryPage inventoryPage = new LoginPage()
                .loginAs(TestData.STANDARD_USER, TestData.DEFAULT_PASSWORD)
                .addProductToCart(TestData.BACKPACK)
                .addProductToCart(TestData.BIKE_LIGHT);

        Assert.assertEquals(inventoryPage.getCartBadgeCount(), 2, "Cart badge should show 2 items.");

        CartPage cartPage = inventoryPage.openCart();
        Assert.assertTrue(cartPage.isProductInCart(TestData.BACKPACK), "Backpack should be in cart.");
        Assert.assertTrue(cartPage.isProductInCart(TestData.BIKE_LIGHT), "Bike Light should be in cart.");

        cartPage.removeProduct(TestData.BIKE_LIGHT);
        Assert.assertEquals(cartPage.getCartItemCount(), 1, "Cart should have 1 item after removal.");
        Assert.assertFalse(cartPage.isProductInCart(TestData.BIKE_LIGHT), "Bike Light should be removed.");
    }

    @Test(groups = {"regression"}, description = "Verify Continue Shopping returns to inventory while preserving cart items")
    @Story("Continue Shopping")
    @Severity(SeverityLevel.NORMAL)
    public void continueShoppingPreservesCartItems() {
        InventoryPage inventoryPage = new LoginPage()
                .loginAs(TestData.STANDARD_USER, TestData.DEFAULT_PASSWORD)
                .addProductToCart(TestData.BACKPACK)
                .openCart()
                .continueShopping();

        Assert.assertTrue(inventoryPage.isPageLoaded(), "Inventory page should load after Continue Shopping.");
        Assert.assertEquals(inventoryPage.getCartBadgeCount(), 1, "Cart badge count should be preserved.");
    }
}
