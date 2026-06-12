package com.dreamportal.pages;

import com.dreamportal.utils.WaitUtil;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.Set;

/**
 * Page Object for the Dream Portal home page (index.html).
 *
 * Structure observed from the live site:
 *   - Loading overlay: div.loader or div#loader
 *   - Main content:    main.main-container
 *   - "My Dreams" button: an anchor or button that opens two new tabs
 */
public class HomePage extends BasePage {

    // ---- Loading Animation Elements ----
    @FindBy(css = ".loader, #loader, .loading-screen, .loading-overlay, [class*='loader']")
    private WebElement loadingOverlay;

    // Fallback: look for any element with display:flex that is the loader
    private final By loaderLocator = By.cssSelector(
            ".loader, #loader, .loading-screen, .loading-overlay, [class*='loader'], [id*='loader']"
    );

    // ---- Main Content Elements ----
    @FindBy(css = "main.main-container, .main-container")
    private WebElement mainContainer;

    @FindBy(css = ".content-wrapper, .content-wrapper h1, main h1, .portal-title")
    private WebElement mainHeading;

    // "My Dreams" button — observed as an <a> or <button> tag
    @FindBy(xpath = "//a[contains(text(),'My Dreams')] | //button[contains(text(),'My Dreams')] | //*[contains(@class,'dreams-btn')] | //*[contains(@class,'my-dreams')]")
    private WebElement myDreamsButton;

    // ---- Constructed page URL ----
    private final String pageUrl;

    public HomePage(String baseUrl) {
        super();
        this.pageUrl = baseUrl;
    }

    // ========================================================
    // Navigation
    // ========================================================

    @Step("Open Dream Portal Home Page")
    public void open() {
        navigateTo(pageUrl);
        log.info("Opened Dream Portal home page at: {}", pageUrl);
    }

    // ========================================================
    // Loading Animation
    // ========================================================

    /**
     * Checks if the loading overlay is currently visible.
     * Returns true even immediately after page load when loader is shown.
     */
    @Step("Check if loading animation is visible")
    public boolean isLoadingAnimationVisible() {
        try {
            WebElement loader = driver.findElement(loaderLocator);
            boolean displayed = loader.isDisplayed();
            log.debug("Loading animation displayed: {}", displayed);
            return displayed;
        } catch (Exception e) {
            log.debug("Loading element not found: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Waits for the loading animation to disappear.
     * The site shows a loading screen for ~3 seconds.
     *
     * @param timeoutSeconds maximum seconds to wait
     * @return true if loader disappeared within timeout
     */
    @Step("Wait for loading animation to disappear (timeout: {timeoutSeconds}s)")
    public boolean waitForLoadingToFinish(int timeoutSeconds) {
        log.info("Waiting up to {}s for loading animation to disappear...", timeoutSeconds);
        try {
            boolean disappeared = WaitUtil.waitForInvisibility(driver, loaderLocator, timeoutSeconds);
            if (disappeared) {
                log.info("Loading animation disappeared.");
            } else {
                log.warn("Loading animation did NOT disappear within {}s", timeoutSeconds);
            }
            return disappeared;
        } catch (Exception e) {
            log.info("Loader element not present (may have already disappeared): {}", e.getMessage());
            return true; // Element not in DOM = not visible
        }
    }

    // ========================================================
    // Main Content Visibility
    // ========================================================

    /**
     * Checks if the main content area is visible after loading.
     */
    @Step("Check if main content is visible")
    public boolean isMainContentVisible() {
        try {
            WaitUtil.waitForVisibility(driver, mainContainer);
            boolean visible = mainContainer.isDisplayed();
            log.info("Main content visible: {}", visible);
            return visible;
        } catch (Exception e) {
            log.warn("Main container not visible: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Checks if the "My Dreams" button is visible and enabled.
     */
    @Step("Check if 'My Dreams' button is visible")
    public boolean isMyDreamsButtonVisible() {
        try {
            WaitUtil.waitForVisibility(driver, myDreamsButton);
            boolean visible = myDreamsButton.isDisplayed();
            log.info("'My Dreams' button visible: {}", visible);
            return visible;
        } catch (Exception e) {
            log.warn("'My Dreams' button not visible: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Gets the text of the My Dreams button for assertion.
     */
    public String getMyDreamsButtonText() {
        try {
            return myDreamsButton.getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    // ========================================================
    // Navigation via "My Dreams" Button
    // ========================================================

    /**
     * Clicks the "My Dreams" button and waits for new tabs to open.
     *
     * @return Set of all window handles after clicking
     */
    @Step("Click 'My Dreams' button and collect opened tabs")
    public Set<String> clickMyDreamsAndGetNewTabs() {
        String originalWindow = driver.getWindowHandle();
        log.info("Clicking 'My Dreams' button...");

        try {
            WaitUtil.waitForClickability(driver, myDreamsButton);
            myDreamsButton.click();
        } catch (Exception e) {
            log.warn("Regular click failed, trying JavaScript click: {}", e.getMessage());
            executeScript("arguments[0].click();", myDreamsButton);
        }

        // Wait for new tabs to appear (expecting 2 new tabs = 3 total windows)
        try {
            WaitUtil.waitForNumberOfWindows(driver, 3);
        } catch (Exception e) {
            log.warn("Timed out waiting for 3 windows; current count: {}", driver.getWindowHandles().size());
        }

        Set<String> allHandles = driver.getWindowHandles();
        log.info("Total windows/tabs after click: {}", allHandles.size());
        return allHandles;
    }

    /**
     * Returns the URL of the tab at the given index (0-based).
     * Includes a wait for page readiness after switching to handle renderer startup delay.
     */
    @Step("Get URL of tab at index {index}")
    public String getUrlOfTab(int index) {
        Object[] handles = driver.getWindowHandles().toArray();
        if (index >= handles.length) {
            throw new RuntimeException("Tab index " + index + " out of bounds (" + handles.length + " tabs)");
        }
        driver.switchTo().window((String) handles[index]);

        // Wait for renderer/page to be ready before reading URL (prevents TimeoutException)
        try {
            WaitUtil.waitForPageLoad(driver);
        } catch (Exception e) {
            log.debug("waitForPageLoad timed out on tab[{}], trying sleep fallback: {}", index, e.getMessage());
            WaitUtil.sleep(2000);
        }

        // Retry getCurrentUrl up to 3 times with a small sleep between attempts
        String url = "about:blank";
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                url = driver.getCurrentUrl();
                if (url != null && !url.equals("about:blank") && !url.isEmpty()) {
                    break;
                }
                log.debug("Tab[{}] URL is '{}' on attempt {}, retrying...", index, url, attempt);
                WaitUtil.sleep(1500);
            } catch (Exception e) {
                log.warn("Attempt {}/3 to get URL of tab[{}] failed: {}", attempt, index, e.getMessage());
                WaitUtil.sleep(1500);
            }
        }

        log.info("Tab[{}] URL: {}", index, url);
        return url;
    }

    /** Returns the number of currently open browser windows/tabs. */
    public int getOpenTabCount() {
        return driver.getWindowHandles().size();
    }
}
