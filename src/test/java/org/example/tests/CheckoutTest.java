package org.example.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.example.base.BaseTest;
import org.example.pages.CheckoutCompletePage;
import org.example.pages.CheckoutOverviewPage;
import org.example.pages.CheckoutPage;
import org.example.pages.InventoryPage;
import org.example.pages.LoginPage;
import org.example.testdata.TestData;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * End-to-end checkout flow and customer validation tests on SauceDemo.
 */
@Epic("SauceDemo E2E")
@Feature("Checkout")
public class CheckoutTest extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "Verify end-to-end purchase verifies totals and completes with order confirmation")
    @Story("Complete E2E Purchase")
    @Severity(SeverityLevel.BLOCKER)
    public void completeEndToEndCheckoutFlow() {
        CheckoutOverviewPage overviewPage = new LoginPage()
                .loginAs(TestData.STANDARD_USER, TestData.DEFAULT_PASSWORD)
                .addProductToCart(TestData.BACKPACK)
                .openCart()
                .proceedToCheckout()
                .fillCustomerInfo(TestData.FIRST_NAME, TestData.LAST_NAME, TestData.POSTAL_CODE)
                .clickContinue();

        Assert.assertTrue(overviewPage.getItemNames().contains(TestData.BACKPACK),
                "Checkout overview should list the selected product.");
        double expectedTotal = Math.round((overviewPage.getItemSubtotal() + overviewPage.getTax()) * 100.0) / 100.0;
        Assert.assertEquals(overviewPage.getTotal(), expectedTotal, 0.01,
                "Order total should equal item subtotal plus tax.");

        CheckoutCompletePage completePage = overviewPage.clickFinish();
        Assert.assertEquals(
                completePage.getConfirmationMessage(),
                TestData.ORDER_CONFIRMATION_HEADER,
                "Order confirmation header should be displayed after finishing checkout."
        );

        InventoryPage inventoryPage = completePage.backHome();
        Assert.assertTrue(inventoryPage.isPageLoaded(), "Back Home should return to Products page.");
    }

    @DataProvider(name = "missingCustomerFields", parallel = true)
    public Object[][] missingCustomerFields() {
        return new Object[][]{
                {"", TestData.LAST_NAME, TestData.POSTAL_CODE, "First Name is required"},
                {TestData.FIRST_NAME, "", TestData.POSTAL_CODE, "Last Name is required"},
                {TestData.FIRST_NAME, TestData.LAST_NAME, "", "Postal Code is required"}
        };
    }

    @Test(dataProvider = "missingCustomerFields", groups = {"negative", "regression"},
            description = "Verify checkout validates required customer information fields")
    @Story("Customer Info Validation")
    @Severity(SeverityLevel.NORMAL)
    public void checkoutWithMissingFieldShowsValidationError(
            String firstName, String lastName, String postalCode, String expectedError) {
        CheckoutPage checkoutPage = new LoginPage()
                .loginAs(TestData.STANDARD_USER, TestData.DEFAULT_PASSWORD)
                .addProductToCart(TestData.BACKPACK)
                .openCart()
                .proceedToCheckout()
                .fillCustomerInfo(firstName, lastName, postalCode)
                .clickContinueExpectingError();

        Assert.assertTrue(
                checkoutPage.getErrorMessage().contains(expectedError),
                "Expected validation error '" + expectedError + "' but got: " + checkoutPage.getErrorMessage()
        );
    }
}
