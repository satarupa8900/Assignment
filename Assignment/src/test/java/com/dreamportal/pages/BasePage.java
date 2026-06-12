package com.dreamportal.pages;

import com.dreamportal.utils.DriverManager;
import com.dreamportal.utils.WaitUtil;
import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

/**
 * Abstract base class for all Page Objects.
 * Provides common utilities like navigate(), getTitle(), JS executor, and wait helpers.
 */
public abstract class BasePage {

    protected final Logger log;
    protected final WebDriver driver;

    protected BasePage() {
        this.driver = DriverManager.getDriver();
        this.log = LogManager.getLogger(this.getClass());
        PageFactory.initElements(driver, this);
    }

    /**
     * Navigate to a URL and wait for page to fully load.
     */
    @Step("Navigate to: {url}")
    public void navigateTo(String url) {
        log.info("Navigating to: {}", url);
        driver.get(url);
        WaitUtil.waitForPageLoad(driver);
    }

    /** Returns the current page title. */
    public String getPageTitle() {
        return driver.getTitle();
    }

    /** Returns the current URL. */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /** Checks if an element is displayed (safe — returns false if element is not present). */
    protected boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /** Executes JavaScript in the browser. */
    protected Object executeScript(String script, Object... args) {
        return ((JavascriptExecutor) driver).executeScript(script, args);
    }

    /** Gets a CSS property value from an element using JavaScript. */
    protected String getCssPropertyJs(WebElement element, String property) {
        return (String) executeScript(
                "return window.getComputedStyle(arguments[0]).getPropertyValue('" + property + "');",
                element
        );
    }

    /** Switches to a new window/tab by index (0-based). */
    protected void switchToWindow(int index) {
        Object[] handles = driver.getWindowHandles().toArray();
        if (index < handles.length) {
            driver.switchTo().window((String) handles[index]);
            log.info("Switched to window[{}]: {}", index, driver.getCurrentUrl());
        } else {
            throw new RuntimeException("Window index " + index + " not found. Only " + handles.length + " window(s) open.");
        }
    }

    /** Switches back to the original (first) window. */
    protected void switchToMainWindow() {
        switchToWindow(0);
    }
}
