package com.framework.tests;

import com.framework.core.ConfigManager;
import com.framework.core.PlaywrightManager;
import com.framework.core.TestStatusManager;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

public abstract class BaseTest {
    protected static ConfigManager config;
    protected static PlaywrightManager playwrightManager;
    protected static TestStatusManager statusManager;
    protected Page page;

    @BeforeAll
    static void beforeAll() {
        config = ConfigManager.getInstance();
        playwrightManager = PlaywrightManager.getInstance();
        statusManager = TestStatusManager.getInstance();
    }

    @AfterEach
    void afterEach() {
        if (page != null) {
            page.close();
        }
    }

    @AfterAll
    static void afterAll() {
        if (playwrightManager != null) {
            playwrightManager.close();
        }
        if (statusManager != null) {
            statusManager.writeReport();
        }
    }
}
