# Playwright MCP Framework

This repository contains a Java-based Playwright automation framework with UI testing, API validation, Snowflake database validation, and Excel reporting.

## Features
- UI automation using Playwright Java and Page Object Model (POM)
- API requests with bearer token authentication
- Snowflake JDBC connectivity and result validation
- Excel-based reports with a failure sheet and screenshot references
- Singleton utilities and reusable core helpers
- Test case numbering and generic extension points for new tests

## Run tests

1. Install Playwright browsers:
   ```bash
   mvn playwright:install
   ```
2. Run the test suite:
   ```bash
   mvn test
   ```

## Configuration

Edit `src/main/resources/config.properties` before running tests to add the correct environment, token, and Snowflake credentials.

## Reports

After test execution, the Excel report is generated at `target/test-reports/FrameworkTestReport.xlsx` and screenshots are stored under `target/test-reports/screenshots`.
