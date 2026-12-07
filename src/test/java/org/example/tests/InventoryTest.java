package org.example.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.example.base.BaseTest;
import org.example.pages.InventoryPage;
import org.example.pages.InventoryPage.SortOption;
import org.example.pages.LoginPage;
import org.example.pages.ProductDetailsPage;
import org.example.testdata.TestData;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Product catalog, sorting, and product details tests on SauceDemo inventory page.
 */
@Epic("SauceDemo E2E")
@Feature("Product Catalog & Details")
public class InventoryTest extends BaseTest {

    @DataProvider(name = "priceSortOptions", parallel = true)
    public Object[][] priceSortOptions() {
        return new Object[][]{
                {SortOption.PRICE_ASC, true},
                {SortOption.PRICE_DESC, false}
        };
    }

    @Test(dataProvider = "priceSortOptions", groups = {"regression"},
            description = "Verify sorting products by price orders prices correctly")
    @Story("Sort Products by Price")
    @Severity(SeverityLevel.NORMAL)
    public void sortProductsByPrice(SortOption option, boolean ascending) {
        InventoryPage inventoryPage = new LoginPage()
                .loginAs(TestData.STANDARD_USER, TestData.DEFAULT_PASSWORD)
                .sortBy(option);

        List<Double> actualPrices = inventoryPage.getProductPrices();
        List<Double> expectedSorted = new ArrayList<>(actualPrices);
        expectedSorted.sort(ascending ? Comparator.naturalOrder() : Comparator.reverseOrder());

        Assert.assertEquals(actualPrices, expectedSorted, "Products should be sorted by " + option.getVisibleText());
    }

    @DataProvider(name = "nameSortOptions", parallel = true)
    public Object[][] nameSortOptions() {
        return new Object[][]{
                {SortOption.NAME_ASC, true},
                {SortOption.NAME_DESC, false}
        };
    }

    @Test(dataProvider = "nameSortOptions", groups = {"regression"},
            description = "Verify sorting products by name orders titles alphabetically")
    @Story("Sort Products by Name")
    @Severity(SeverityLevel.NORMAL)
    public void sortProductsByName(SortOption option, boolean ascending) {
        InventoryPage inventoryPage = new LoginPage()
                .loginAs(TestData.STANDARD_USER, TestData.DEFAULT_PASSWORD)
                .sortBy(option);

        List<String> actualNames = inventoryPage.getProductNames();
        List<String> expectedSorted = new ArrayList<>(actualNames);
        expectedSorted.sort(ascending ? Comparator.naturalOrder() : Collections.reverseOrder());

        Assert.assertEquals(actualNames, expectedSorted, "Products should be sorted by " + option.getVisibleText());
    }

    @Test(groups = {"regression"}, description = "Verify opening product details and adding item to cart")
    @Story("Product Details Page")
    @Severity(SeverityLevel.NORMAL)
    public void openProductDetailsAndAddToCart() {
        ProductDetailsPage detailsPage = new LoginPage()
                .loginAs(TestData.STANDARD_USER, TestData.DEFAULT_PASSWORD)
                .openProductDetails(TestData.BACKPACK);

        Assert.assertEquals(detailsPage.getProductName(), TestData.BACKPACK, "Product title should match.");
        Assert.assertTrue(detailsPage.getProductPrice() > 0, "Product price should be positive.");
        Assert.assertFalse(detailsPage.getProductDescription().isBlank(), "Product description should not be blank.");

        InventoryPage inventoryPage = detailsPage
                .addToCart()
                .backToProducts();

        Assert.assertEquals(inventoryPage.getCartBadgeCount(), 1, "Cart badge should reflect 1 item added from details.");
    }
}
