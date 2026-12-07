package org.example.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.example.base.BaseTest;
import org.example.pages.InventoryPage;
import org.example.pages.LoginPage;
import org.example.testdata.TestData;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Authentication tests against SauceDemo (valid login, locked/invalid users, and logout).
 */
@Epic("SauceDemo E2E")
@Feature("Authentication")
public class LoginTest extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "Verify standard_user can log in and view the Products page")
    @Story("Valid Login")
    @Severity(SeverityLevel.BLOCKER)
    public void validLoginShouldOpenProductsPage() {
        InventoryPage inventoryPage = new LoginPage()
                .loginAs(TestData.STANDARD_USER, TestData.DEFAULT_PASSWORD);

        Assert.assertTrue(inventoryPage.isPageLoaded(), "Products page should load after valid login.");
        Assert.assertEquals(inventoryPage.getProductCount(), 6, "Expected 6 products on inventory page.");
    }

    @DataProvider(name = "invalidLoginData", parallel = true)
    public Object[][] invalidLoginData() {
        return new Object[][]{
                {TestData.LOCKED_OUT_USER, TestData.DEFAULT_PASSWORD, "Sorry, this user has been locked out."},
                {"wrong_user", "wrong_pass", "Username and password do not match any user in this service"},
                {"", TestData.DEFAULT_PASSWORD, "Username is required"},
                {TestData.STANDARD_USER, "", "Password is required"}
        };
    }

    @Test(dataProvider = "invalidLoginData", groups = {"negative", "regression"},
            description = "Verify invalid, locked, or missing credentials show expected error")
    @Story("Invalid Login Validation")
    @Severity(SeverityLevel.NORMAL)
    public void invalidLoginShouldShowError(String username, String password, String expectedError) {
        LoginPage loginPage = new LoginPage()
                .loginExpectingError(username, password);

        Assert.assertTrue(
                loginPage.getErrorMessage().contains(expectedError),
                "Expected error not shown. Actual: " + loginPage.getErrorMessage()
        );
    }

    @Test(groups = {"smoke", "regression"}, description = "Verify logged-in user can log out via the sidebar menu")
    @Story("Logout")
    @Severity(SeverityLevel.CRITICAL)
    public void userShouldBeAbleToLogout() {
        LoginPage loginPage = new LoginPage()
                .loginAs(TestData.STANDARD_USER, TestData.DEFAULT_PASSWORD)
                .logout();

        Assert.assertTrue(loginPage.isLoginButtonDisplayed(), "Login button should be visible after logout.");
    }
}
