# Framework Overview

## Purpose

This framework is designed to support Playwright-based Java automation for UI, API, and Snowflake database validation. It provides a reusable architecture for extending test coverage with minimal changes.

## Architecture

Packages:
- `com.framework.core`: configuration, browser management, API client, DB client, reporting, and validation utilities
- `com.framework.pages`: page object classes for UI flows
- `com.framework.tests`: base test classes and concrete test cases

## Key patterns

- Page Object Model (POM) for UI screen abstraction
- Singleton design for shared services like Playwright manager and configuration
- Utility methods for reusable validation, file creation, screenshots, and reporting
- Test listener for failure capture and reporting integration

## Extension guidelines

- Add new test cases by creating new JUnit test methods in `src/test/java/com/framework/tests`
- Use `recordTestSuccess` in each successful test path
- Add related page object methods to `src/main/java/com/framework/pages`
- Add new API and DB helpers in `src/main/java/com/framework/core`
- Keep reusable logic in `ConfigManager`, `ValidationUtils`, or `ExcelReporter`

## Sample capabilities

- UI: login validation against a sample web application
- API: token-authenticated GET request and JSON response validation
- DB: Snowflake sample query execution and result assertion
- Reporting: a workbook containing summary results and a dedicated failure sheet
