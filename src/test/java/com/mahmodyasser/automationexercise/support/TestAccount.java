package com.mahmodyasser.automationexercise.support;

/**
 * Credentials for AuthAccountTest's own registered account (unique email per
 * JVM run). CheckoutTest registers a separate account of its own; each class
 * deletes its account in @AfterClass(alwaysRun = true).
 */
public final class TestAccount {
    public static final String NAME = "Mahmod QA";
    public static final String EMAIL = "qa_" + System.currentTimeMillis() + "@test.com";
    public static final String PASSWORD = "Test@1234";

    private TestAccount() {
    }
}
