package com.framework.core;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.Picture;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ExcelReporter {
    private final ConfigManager config;
    private final Workbook workbook;
    private final Sheet summarySheet;
    private final Sheet failureSheet;
    private final Sheet passedSheet;
    private final List<String[]> summaryRows;
    private final List<String[]> failureRows;
    private final List<String[]> passedRows;

    public ExcelReporter() {
        config = ConfigManager.getInstance();
        workbook = new XSSFWorkbook();
        summarySheet = workbook.createSheet("Summary");
        passedSheet = workbook.createSheet("Passed");
        failureSheet = workbook.createSheet("Failures");
        summaryRows = new ArrayList<>();
        passedRows = new ArrayList<>();
        failureRows = new ArrayList<>();
        createSummaryHeader();
        createPassedHeader();
        createFailureHeader();
    }

    private void createSummaryHeader() {
        Row header = summarySheet.createRow(0);
        header.createCell(0).setCellValue("Test Case ID");
        header.createCell(1).setCellValue("Test Case Name");
        header.createCell(2).setCellValue("Description");
        header.createCell(3).setCellValue("Status");
        header.createCell(4).setCellValue("Screenshot");
        header.createCell(5).setCellValue("Error Message");
    }

    private void createFailureHeader() {
        Row header = failureSheet.createRow(0);
        header.createCell(0).setCellValue("Test Case ID");
        header.createCell(1).setCellValue("Test Case Name");
        header.createCell(2).setCellValue("Description");
        header.createCell(3).setCellValue("Screenshot");
        header.createCell(4).setCellValue("Error Message");
    }

    private void createPassedHeader() {
        Row header = passedSheet.createRow(0);
        header.createCell(0).setCellValue("Test Case ID");
        header.createCell(1).setCellValue("Test Case Name");
        header.createCell(2).setCellValue("Description");
        header.createCell(3).setCellValue("Screenshot");
    }

    public void addSummary(String testCaseId, String testCaseName, String description, String status, String screenshotPath, String errorMessage) {
        summaryRows.add(new String[]{testCaseId, testCaseName, description, status, screenshotPath, errorMessage});
    }

    public void addFailure(String testCaseId, String testCaseName, String description, String screenshotPath, String errorMessage) {
        failureRows.add(new String[]{testCaseId, testCaseName, description, screenshotPath, errorMessage});
    }

    public void addPassed(String testCaseId, String testCaseName, String description, String screenshotPath) {
        passedRows.add(new String[]{testCaseId, testCaseName, description, screenshotPath});
    }

    public void writeReport() {
        writeSheet(summarySheet, summaryRows);
        writeSheet(passedSheet, passedRows);
        writeSheet(failureSheet, failureRows);
        try {
            Path configuredPath = Path.of(config.getReportPath());
            Path reportDir = configuredPath.getParent();
            if (reportDir != null) {
                Files.createDirectories(reportDir);
            }
            String baseName = configuredPath.getFileName().toString();
            String nameWithoutExt = baseName.replaceFirst("\\.[^\\.]+$", "");
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
            String finalName = nameWithoutExt + "_" + timestamp + ".xlsx";
            Path finalPath = (reportDir == null) ? Path.of(finalName) : reportDir.resolve(finalName);
            try (FileOutputStream outputStream = new FileOutputStream(finalPath.toFile())) {
                workbook.write(outputStream);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to write Excel report", e);
        }
    }

    private void writeSheet(Sheet sheet, List<String[]> rows) {
        int rowIndex = 1;
        int screenshotCol = findScreenshotColumn(sheet);
        CreationHelper helper = workbook.getCreationHelper();
        Drawing<?> drawing = sheet.createDrawingPatriarch();
        for (String[] rowData : rows) {
            Row row = sheet.createRow(rowIndex);
            for (int i = 0; i < rowData.length; i++) {
                Cell cell = row.createCell(i);
                String val = rowData[i] == null ? "" : rowData[i];
                if (i == screenshotCol && val.length() > 0) {
                    // attempt to embed image
                    Path imgPath = Paths.get(val);
                    if (!imgPath.isAbsolute()) {
                        imgPath = Paths.get(config.getScreenshotPath()).resolve(val).normalize();
                    }
                    try {
                        if (Files.exists(imgPath)) {
                            byte[] bytes = Files.readAllBytes(imgPath);
                            int pictureType = detectPictureType(imgPath.toString());
                            int pictureIdx = workbook.addPicture(bytes, pictureType);
                            ClientAnchor anchor = helper.createClientAnchor();
                            anchor.setCol1(i);
                            anchor.setRow1(rowIndex);
                            anchor.setCol2(i + 1);
                            anchor.setRow2(rowIndex + 1);
                            Picture pict = drawing.createPicture(anchor, pictureIdx);
                            pict.resize(1.0);
                            row.setHeightInPoints(120);
                        } else {
                            cell.setCellValue(val);
                        }
                    } catch (Exception e) {
                        cell.setCellValue(val);
                    }
                } else {
                    cell.setCellValue(val);
                }
            }
            rowIndex++;
        }
        for (int i = 0; i < sheet.getRow(0).getLastCellNum(); i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private int findScreenshotColumn(Sheet sheet) {
        Row header = sheet.getRow(0);
        if (header == null) return -1;
        for (int i = 0; i < header.getLastCellNum(); i++) {
            if (header.getCell(i) != null) {
                String hv = header.getCell(i).getStringCellValue();
                if (hv != null && hv.equalsIgnoreCase("Screenshot")) {
                    return i;
                }
            }
        }
        return -1;
    }

    private int detectPictureType(String filename) {
        String lower = filename.toLowerCase();
        if (lower.endsWith(".png")) return Workbook.PICTURE_TYPE_PNG;
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return Workbook.PICTURE_TYPE_JPEG;
        if (lower.endsWith(".gif")) return Workbook.PICTURE_TYPE_PNG;
        return Workbook.PICTURE_TYPE_PNG;
    }
}
