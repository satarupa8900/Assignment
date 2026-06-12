package com.dreamportal.tests;

import com.dreamportal.utils.ConfigManager;
import com.dreamportal.utils.DriverManager;
import com.dreamportal.utils.ScreenshotUtil;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.lang.reflect.Method;

/**
 * Abstract base class for all test classes.
 * Manages WebDriver lifecycle (init before test, quit after test).
 * All test classes must extend this.
 */
public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(this.getClass());
    protected final ConfigManager config = ConfigManager.getInstance();

    @BeforeMethod(alwaysRun = true)
    public void setUp(Method method) {
        log.info("╔══════════════════════════════════════════════════");
        log.info("║ STARTING TEST: {}.{}", this.getClass().getSimpleName(), method.getName());
        log.info("╚══════════════════════════════════════════════════");

        // Add test name to Allure report thread
        Allure.getLifecycle().updateTestCase(tc ->
                tc.setName(method.getName())
        );

        DriverManager.initDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String status = getStatusString(result.getStatus());

        log.info("╔══════════════════════════════════════════════════");
        log.info("║ TEST {}: {}", status, testName);
        if (result.getThrowable() != null) {
            log.error("║ ERROR: {}", result.getThrowable().getMessage());
        }
        log.info("╚══════════════════════════════════════════════════");

        DriverManager.quitDriver();
    }

    private String getStatusString(int status) {
        switch (status) {
            case ITestResult.SUCCESS: return "PASSED ✅";
            case ITestResult.FAILURE: return "FAILED ❌";
            case ITestResult.SKIP:    return "SKIPPED ⏭";
            default:                   return "UNKNOWN";
        }
    }
}
