package com.framework.core;

import com.microsoft.playwright.Page;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class TestStatusManager {
    private static TestStatusManager instance;
    private final ExcelReporter excelReporter;
    private final ConfigManager config;

    private TestStatusManager() {
        excelReporter = new ExcelReporter();
        config = ConfigManager.getInstance();
    }

    public static TestStatusManager getInstance() {
        if (instance == null) {
            synchronized (TestStatusManager.class) {
                if (instance == null) {
                    instance = new TestStatusManager();
                }
            }
        }
        return instance;
    }

    public void recordTestResult(String testCaseId, String testCaseName, String description, String status, Page page, String errorMessage) {
        String screenshotPath = null;
        if (page != null) {
            screenshotPath = takeScreenshot(testCaseId, page);
        }
        excelReporter.addSummary(testCaseId, testCaseName, description, status, screenshotPath, errorMessage);
        if ("FAILED".equalsIgnoreCase(status) || "ERROR".equalsIgnoreCase(status)) {
            excelReporter.addFailure(testCaseId, testCaseName, description, screenshotPath, errorMessage);
        } else if ("PASSED".equalsIgnoreCase(status)) {
            excelReporter.addPassed(testCaseId, testCaseName, description, screenshotPath);
        }
    }

    private String takeScreenshot(String testCaseId, Page page) {
        try {
            Path screenshotDir = Path.of(config.getScreenshotPath());
            Files.createDirectories(screenshotDir);
            String fileName = String.format("%s-%s.png", testCaseId, System.currentTimeMillis());
            Path targetPath = screenshotDir.resolve(fileName);
            page.screenshot(new Page.ScreenshotOptions().setPath(targetPath));
            return targetPath.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to capture screenshot", e);
        }
    }

    public void writeReport() {
        excelReporter.writeReport();
    }
}
