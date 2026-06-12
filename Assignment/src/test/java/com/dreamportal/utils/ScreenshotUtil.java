package com.dreamportal.utils;

import io.qameta.allure.Attachment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utility class for capturing and saving screenshots.
 * Screenshots are saved both to disk and attached to Allure reports.
 */
public class ScreenshotUtil {

    private static final Logger log = LogManager.getLogger(ScreenshotUtil.class);
    private static final ConfigManager config = ConfigManager.getInstance();
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    private ScreenshotUtil() {}

    /**
     * Takes a screenshot, saves it to disk, and attaches it to Allure report.
     *
     * @param testName Name of the test for the filename.
     * @return Path of the saved screenshot file.
     */
    public static String takeScreenshot(String testName) {
        WebDriver driver = DriverManager.getDriver();
        if (!(driver instanceof TakesScreenshot)) {
            log.warn("Driver does not support screenshots.");
            return null;
        }

        try {
            // Capture screenshot as bytes
            byte[] screenshotBytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);

            // Save to disk
            String timestamp = LocalDateTime.now().format(FORMATTER);
            String fileName = testName.replaceAll("[^a-zA-Z0-9_\\-]", "_") + "_" + timestamp + ".png";
            Path screenshotDir = Paths.get(config.getScreenshotsDir());
            Files.createDirectories(screenshotDir);
            Path screenshotPath = screenshotDir.resolve(fileName);
            Files.write(screenshotPath, screenshotBytes);

            log.info("Screenshot saved: {}", screenshotPath.toAbsolutePath());

            // Attach to Allure
            attachScreenshotToAllure(screenshotBytes);

            return screenshotPath.toString();

        } catch (Exception e) {
            log.error("Failed to take screenshot for test '{}': {}", testName, e.getMessage());
            return null;
        }
    }

    @Attachment(value = "Page Screenshot", type = "image/png")
    public static byte[] attachScreenshotToAllure(byte[] screenshotBytes) {
        return screenshotBytes;
    }

    /**
     * Convenience method to take a screenshot on test failure.
     */
    public static void takeFailureScreenshot(String testName) {
        if (config.takeScreenshotOnFailure()) {
            log.info("Capturing failure screenshot for: {}", testName);
            takeScreenshot("FAILED_" + testName);
        }
    }
}
