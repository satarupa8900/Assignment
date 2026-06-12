package com.dreamportal.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.By;

import java.time.Duration;

/**
 * Reusable wait and interaction utilities built on WebDriverWait.
 */
public class WaitUtil {

    private static final Logger log = LogManager.getLogger(WaitUtil.class);
    private static final ConfigManager config = ConfigManager.getInstance();

    private WaitUtil() {}

    private static WebDriverWait getWait(WebDriver driver, int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
    }

    private static WebDriverWait getWait(WebDriver driver) {
        return getWait(driver, config.getExplicitWait());
    }

    /** Wait until an element is visible on the page. */
    public static WebElement waitForVisibility(WebDriver driver, WebElement element) {
        log.debug("Waiting for element visibility: {}", element);
        return getWait(driver).until(ExpectedConditions.visibilityOf(element));
    }

    /** Wait until an element located by a locator is visible. */
    public static WebElement waitForVisibility(WebDriver driver, By locator) {
        log.debug("Waiting for visibility of: {}", locator);
        return getWait(driver).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Wait until an element becomes invisible / disappears. */
    public static boolean waitForInvisibility(WebDriver driver, By locator) {
        log.debug("Waiting for invisibility of: {}", locator);
        return getWait(driver, config.getLoadingAnimationTimeout() + 5)
                .until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /** Wait until an element becomes invisible with custom timeout. */
    public static boolean waitForInvisibility(WebDriver driver, By locator, int timeoutSeconds) {
        log.debug("Waiting for invisibility of: {} (timeout={}s)", locator, timeoutSeconds);
        return getWait(driver, timeoutSeconds)
                .until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /** Wait until an element is clickable. */
    public static WebElement waitForClickability(WebDriver driver, WebElement element) {
        log.debug("Waiting for clickability of element");
        return getWait(driver).until(ExpectedConditions.elementToBeClickable(element));
    }

    /** Wait until page title contains text. */
    public static boolean waitForTitleContains(WebDriver driver, String title) {
        log.debug("Waiting for title to contain: '{}'", title);
        return getWait(driver).until(ExpectedConditions.titleContains(title));
    }

    /** Wait until page URL contains text. */
    public static boolean waitForUrlContains(WebDriver driver, String url) {
        log.debug("Waiting for URL to contain: '{}'", url);
        return getWait(driver).until(ExpectedConditions.urlContains(url));
    }

    /** Wait until the number of browser windows/tabs equals expected count. */
    public static boolean waitForNumberOfWindows(WebDriver driver, int count) {
        log.debug("Waiting for {} browser window(s)/tab(s)", count);
        return getWait(driver).until(ExpectedConditions.numberOfWindowsToBe(count));
    }

    /** Wait for a specific element to have a CSS property value. */
    public static boolean waitForCssProperty(WebDriver driver, WebElement element,
                                              String cssProperty, String expectedValue) {
        log.debug("Waiting for CSS property '{}' = '{}' on element", cssProperty, expectedValue);
        return getWait(driver).until((ExpectedCondition<Boolean>) d -> {
            String actualValue = element.getCssValue(cssProperty);
            log.debug("  Current '{}' = '{}'", cssProperty, actualValue);
            return actualValue != null && actualValue.contains(expectedValue);
        });
    }

    /** Wait until jQuery/document is ready. */
    public static void waitForPageLoad(WebDriver driver) {
        getWait(driver).until((ExpectedCondition<Boolean>) d -> {
            JavascriptExecutor js = (JavascriptExecutor) d;
            return "complete".equals(js.executeScript("return document.readyState"));
        });
    }

    /** Simple thread sleep (use only when explicit waits are not possible). */
    public static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Sleep interrupted");
        }
    }
}
