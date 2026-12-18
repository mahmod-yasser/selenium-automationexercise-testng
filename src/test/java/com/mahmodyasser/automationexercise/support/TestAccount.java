package com.mahmodyasser.automationexercise.support;

/**
 * The one registered account shared by the sequential auth/checkout classes.
 * A unique email per JVM run keeps reruns independent of previous registrations;
 * the account is deleted as cleanup at the end of the checkout flow.
 */
public final class TestAccount {
    public static final String NAME = "Mahmod QA";
    public static final String EMAIL = "qa_" + System.currentTimeMillis() + "@test.com";
    public static final String PASSWORD = "Test@1234";

    private TestAccount() {
    }
}
