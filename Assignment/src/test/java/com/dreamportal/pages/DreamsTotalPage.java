package com.dreamportal.pages;

import com.dreamportal.utils.WaitUtil;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for dreams-total.html — the Dreams Summary page.
 *
 * Table structure (from HTML):
 *   <table id="dreamsTotal">
 *     <thead> ... </thead>
 *     <tbody>
 *       <tr>
 *         <td>Good Dreams</td>  <td>6</td>
 *       </tr>
 *       ... etc.
 *     </tbody>
 *   </table>
 *
 * Expected values:
 *   Good Dreams:      6
 *   Bad Dreams:       4
 *   Total Dreams:    10
 *   Recurring Dreams: 2
 */
public class DreamsTotalPage extends BasePage {

    // ---- Summary Table ----
    @FindBy(id = "dreamsTotal")
    private WebElement dreamsTotalTable;

    @FindBy(css = "#dreamsTotal tbody tr")
    private List<WebElement> summaryRows;

    // Specific stat rows by label (XPath-based)
    private final By goodDreamsRow    = By.xpath("//td[normalize-space()='Good Dreams']/following-sibling::td");
    private final By badDreamsRow     = By.xpath("//td[normalize-space()='Bad Dreams']/following-sibling::td");
    private final By totalDreamsRow   = By.xpath("//td[normalize-space()='Total Dreams']/following-sibling::td");
    private final By recurringRow     = By.xpath("//td[normalize-space()='Recurring Dreams']/following-sibling::td");

    // Page heading
    @FindBy(css = "h1")
    private WebElement pageHeading;

    private final String pageUrl;

    public DreamsTotalPage(String url) {
        super();
        this.pageUrl = url;
    }

    // ========================================================
    // Navigation
    // ========================================================

    @Step("Open Dreams Total summary page")
    public void open() {
        navigateTo(pageUrl);
        WaitUtil.waitForVisibility(driver, By.id("dreamsTotal"));
        log.info("Opened Dreams Total page.");
    }

    // ========================================================
    // Statistics Accessors
    // ========================================================

    /**
     * Generic helper to read an integer stat from the table.
     */
    private int getStatByLabel(By locator, String label) {
        try {
            WebElement cell = driver.findElement(locator);
            int value = Integer.parseInt(cell.getText().trim());
            log.info("  {} = {}", label, value);
            return value;
        } catch (Exception e) {
            log.error("Could not read stat '{}': {}", label, e.getMessage());
            return -1;
        }
    }

    @Step("Get Good Dreams count")
    public int getGoodDreamsCount() {
        return getStatByLabel(goodDreamsRow, "Good Dreams");
    }

    @Step("Get Bad Dreams count")
    public int getBadDreamsCount() {
        return getStatByLabel(badDreamsRow, "Bad Dreams");
    }

    @Step("Get Total Dreams count")
    public int getTotalDreamsCount() {
        return getStatByLabel(totalDreamsRow, "Total Dreams");
    }

    @Step("Get Recurring Dreams count")
    public int getRecurringDreamsCount() {
        return getStatByLabel(recurringRow, "Recurring Dreams");
    }

    /**
     * Data class holding all summary stats.
     */
    public static class DreamStats {
        public final int goodDreams;
        public final int badDreams;
        public final int totalDreams;
        public final int recurringDreams;

        public DreamStats(int good, int bad, int total, int recurring) {
            this.goodDreams      = good;
            this.badDreams       = bad;
            this.totalDreams     = total;
            this.recurringDreams = recurring;
        }

        @Override
        public String toString() {
            return String.format("DreamStats{good=%d, bad=%d, total=%d, recurring=%d}",
                    goodDreams, badDreams, totalDreams, recurringDreams);
        }
    }

    /**
     * Returns all stats in one object for easy assertion.
     */
    @Step("Read all dream statistics from summary page")
    public DreamStats getAllStats() {
        log.info("Reading all stats from Dreams Total page...");
        DreamStats stats = new DreamStats(
                getGoodDreamsCount(),
                getBadDreamsCount(),
                getTotalDreamsCount(),
                getRecurringDreamsCount()
        );
        log.info("Stats: {}", stats);
        return stats;
    }

    /**
     * Returns all summary row labels as a list (for completeness verification).
     */
    @Step("Get all summary row labels")
    public List<String> getAllSummaryLabels() {
        List<String> labels = new ArrayList<>();
        for (WebElement row : summaryRows) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (!cells.isEmpty()) {
                labels.add(cells.get(0).getText().trim());
            }
        }
        log.info("Summary labels: {}", labels);
        return labels;
    }

    /** Checks whether the summary table is visible on the page. */
    public boolean isTableVisible() {
        return isDisplayed(dreamsTotalTable);
    }

    /** Returns the page heading text. */
    public String getPageHeading() {
        try {
            return pageHeading.getText().trim();
        } catch (Exception e) {
            return "";
        }
    }
}
