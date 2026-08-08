package com.framework.tests;

import com.fasterxml.jackson.databind.JsonNode;
import com.framework.core.ApiClient;
import com.framework.core.DbClient;
import com.framework.core.PlaywrightManager;
import com.framework.core.TestStatusManager;
import com.framework.core.ValidationUtils;
import com.framework.pages.LoginPage;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

public class UiApiDbValidationTest extends BaseTest {
    @Test
    void test001_loginApiDbValidation() {
        String testCaseId = "TC-001";
        String testCaseName = "UI login, API response, Snowflake validation";
        String testDescription = "Validate login flow, authenticated sample API response, and Snowflake query results";

        try {
            page = PlaywrightManager.getInstance().createPage();
            LoginPage loginPage = new LoginPage(page);
            loginPage.navigateToLogin()
                    .enterUsername(config.getUsername())
                    .enterPassword(config.getPassword())
                    .login();

            ValidationUtils.assertTrue("Inventory page should be visible after login", loginPage.isInventoryVisible());

            ApiClient apiClient = new ApiClient();
            JsonNode apiResponse = apiClient.getUsers();
            ValidationUtils.validateApiUsers(apiResponse);

            DbClient dbClient = new DbClient();
            List<Map<String, Object>> results = dbClient.executeQuery(config.getSnowflakeQuery());
            ValidationUtils.validateDbResultsNotEmpty(results);

            statusManager.recordTestResult(testCaseId, testCaseName, testDescription, "PASSED", page, null);
        } catch (Throwable t) {
            statusManager.recordTestResult(testCaseId, testCaseName, testDescription, "FAILED", page, t.getMessage());
            throw t;
        }
    }
}
