package com.sellerops.user;

public enum Role {
    ADMIN("/dashboard"),
    PURCHASING("/purchase-orders"),
    WAREHOUSE("/orders"),
    FINANCE("/settlements");

    private final String homePage;

    Role(String homePage) {
        this.homePage = homePage;
    }

    /** The page shown after login. */
    public String getHomePage() {
        return homePage;
    }
}
