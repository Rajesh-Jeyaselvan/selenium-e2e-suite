package org.example.testdata;

/**
 * Centralized test data constants for SauceDemo E2E tests.
 */
public final class TestData {

    private TestData() {
    }

    // Users & credentials
    public static final String STANDARD_USER = "standard_user";
    public static final String LOCKED_OUT_USER = "locked_out_user";
    public static final String DEFAULT_PASSWORD = "secret_sauce";

    // Products
    public static final String BACKPACK = "Sauce Labs Backpack";
    public static final String BIKE_LIGHT = "Sauce Labs Bike Light";

    // Checkout customer info
    public static final String FIRST_NAME = "Rajesh";
    public static final String LAST_NAME = "J";
    public static final String POSTAL_CODE = "560001";

    // Expected messages
    public static final String ORDER_CONFIRMATION_HEADER = "Thank you for your order!";
}
