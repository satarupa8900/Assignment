package com.dreamportal.utils;

import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestNG Listener that handles screenshot capture on failure
 * and logs test lifecycle events to Log4j2 and Allure.
 */
public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    @Override
    public void onStart(ITestContext context) {
        log.info("====================================================");
        log.info("Test Suite Started: {}", context.getName());
        log.info("====================================================");
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("====================================================");
        log.info("Test Suite Finished: {}", context.getName());
        log.info("  Passed  : {}", context.getPassedTests().size());
        log.info("  Failed  : {}", context.getFailedTests().size());
        log.info("  Skipped : {}", context.getSkippedTests().size());
        log.info("====================================================");
    }

    @Override
    public void onTestStart(ITestResult result) {
        log.info("----------------------------------------------------");
        log.info(">>> TEST STARTED: {}.{}", result.getTestClass().getName(), result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        long duration = result.getEndMillis() - result.getStartMillis();
        log.info("✅ TEST PASSED: {} ({}ms)", result.getName(), duration);

        // Take success screenshot for evidence
        try {
            ScreenshotUtil.takeScreenshot("PASSED_" + result.getName());
        } catch (Exception e) {
            log.debug("Could not capture success screenshot: {}", e.getMessage());
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        long duration = result.getEndMillis() - result.getStartMillis();
        log.error("❌ TEST FAILED: {} ({}ms)", result.getName(), duration);
        log.error("   Reason: {}", result.getThrowable() != null ? result.getThrowable().getMessage() : "Unknown");

        // Attach failure details to Allure
        if (result.getThrowable() != null) {
            Allure.addAttachment("Failure Details", result.getThrowable().getMessage());
        }

        // Take failure screenshot
        ScreenshotUtil.takeFailureScreenshot(result.getName());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("⏭  TEST SKIPPED: {}", result.getName());
        if (result.getThrowable() != null) {
            log.warn("   Skip reason: {}", result.getThrowable().getMessage());
        }
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        log.warn("⚠️  TEST WITHIN SUCCESS PERCENTAGE: {}", result.getName());
    }
}
