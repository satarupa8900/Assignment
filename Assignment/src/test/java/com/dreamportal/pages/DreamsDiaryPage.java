package com.dreamportal.pages;

import com.dreamportal.utils.WaitUtil;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for dreams-diary.html — the Dream Log Table page.
 *
 * Table structure (from HTML):
 *   <table id="dreamsDiary">
 *     <thead>
 *       <tr>
 *         <th>Dream Name</th>
 *         <th>Days Ago</th>
 *         <th>Dream Type</th>
 *       </tr>
 *     </thead>
 *     <tbody>
 *       <tr> ... </tr>  (10 data rows)
 *     </tbody>
 *   </table>
 */
public class DreamsDiaryPage extends BasePage {

    // ---- Table Elements ----
    @FindBy(id = "dreamsDiary")
    private WebElement dreamsTable;

    @FindBy(css = "#dreamsDiary thead tr th")
    private List<WebElement> tableHeaders;

    @FindBy(css = "#dreamsDiary tbody tr")
    private List<WebElement> tableRows;

    // Column indices (0-based)
    private static final int COL_DREAM_NAME = 0;
    private static final int COL_DAYS_AGO   = 1;
    private static final int COL_DREAM_TYPE  = 2;

    private final String pageUrl;

    public DreamsDiaryPage(String url) {
        super();
        this.pageUrl = url;
    }

    // ========================================================
    // Navigation
    // ========================================================

    @Step("Open Dreams Diary page")
    public void open() {
        navigateTo(pageUrl);
        WaitUtil.waitForVisibility(driver, By.id("dreamsDiary"));
        log.info("Opened Dreams Diary page.");
    }

    // ========================================================
    // Table Accessors
    // ========================================================

    /**
     * Returns the total number of data rows in the dream table (excluding header).
     */
    @Step("Get total dream entry count")
    public int getDreamCount() {
        int count = tableRows.size();
        log.info("Total dream entries in table: {}", count);
        return count;
    }

    /**
     * Returns a list of all dream names from the table.
     */
    @Step("Get all dream names")
    public List<String> getAllDreamNames() {
        List<String> names = new ArrayList<>();
        for (WebElement row : tableRows) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() > COL_DREAM_NAME) {
                String name = cells.get(COL_DREAM_NAME).getText().trim();
                names.add(name);
            }
        }
        log.info("Extracted {} dream names: {}", names.size(), names);
        return names;
    }

    /**
     * Returns a list of all dream types from the table.
     */
    @Step("Get all dream types")
    public List<String> getAllDreamTypes() {
        List<String> types = new ArrayList<>();
        for (WebElement row : tableRows) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() > COL_DREAM_TYPE) {
                String type = cells.get(COL_DREAM_TYPE).getText().trim();
                types.add(type);
            }
        }
        log.info("Extracted {} dream types: {}", types.size(), types);
        return types;
    }

    /**
     * Returns a list of all "Days Ago" values from the table.
     */
    @Step("Get all 'Days Ago' values")
    public List<String> getAllDaysAgoValues() {
        List<String> values = new ArrayList<>();
        for (WebElement row : tableRows) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() > COL_DAYS_AGO) {
                String value = cells.get(COL_DAYS_AGO).getText().trim();
                values.add(value);
            }
        }
        log.info("Extracted 'Days Ago' values: {}", values);
        return values;
    }

    /**
     * Represents a single dream table row as a data structure.
     */
    public static class DreamEntry {
        public final String dreamName;
        public final String daysAgo;
        public final String dreamType;
        public final int rowIndex;

        public DreamEntry(int rowIndex, String dreamName, String daysAgo, String dreamType) {
            this.rowIndex = rowIndex;
            this.dreamName = dreamName;
            this.daysAgo = daysAgo;
            this.dreamType = dreamType;
        }

        public boolean isComplete() {
            return dreamName != null && !dreamName.isEmpty()
                    && daysAgo != null && !daysAgo.isEmpty()
                    && dreamType != null && !dreamType.isEmpty();
        }

        @Override
        public String toString() {
            return String.format("Row[%d]: name='%s', daysAgo='%s', type='%s'",
                    rowIndex, dreamName, daysAgo, dreamType);
        }
    }

    /**
     * Returns all dream entries as a list of DreamEntry objects.
     */
    @Step("Get all dream entries as structured objects")
    public List<DreamEntry> getAllDreamEntries() {
        List<DreamEntry> entries = new ArrayList<>();
        int rowIndex = 1;
        for (WebElement row : tableRows) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            String name    = cells.size() > COL_DREAM_NAME ? cells.get(COL_DREAM_NAME).getText().trim() : "";
            String daysAgo = cells.size() > COL_DAYS_AGO   ? cells.get(COL_DAYS_AGO).getText().trim()   : "";
            String type    = cells.size() > COL_DREAM_TYPE  ? cells.get(COL_DREAM_TYPE).getText().trim()  : "";
            DreamEntry entry = new DreamEntry(rowIndex++, name, daysAgo, type);
            entries.add(entry);
            log.debug("  {}", entry);
        }
        log.info("Loaded {} dream entries from table.", entries.size());
        return entries;
    }

    /**
     * Counts dream entries that match a specific type (case-insensitive).
     */
    @Step("Count dreams of type: {type}")
    public long countDreamsByType(String type) {
        return getAllDreamEntries().stream()
                .filter(e -> e.dreamType.equalsIgnoreCase(type))
                .count();
    }

    /**
     * Finds recurring dreams (names that appear more than once).
     * Returns list of recurring dream names.
     */
    @Step("Find recurring dream names")
    public List<String> getRecurringDreamNames() {
        List<String> allNames = getAllDreamNames();
        List<String> recurring = new ArrayList<>();

        for (int i = 0; i < allNames.size(); i++) {
            for (int j = i + 1; j < allNames.size(); j++) {
                if (allNames.get(i).equalsIgnoreCase(allNames.get(j))
                        && !recurring.contains(allNames.get(i))) {
                    recurring.add(allNames.get(i));
                }
            }
        }

        log.info("Recurring dream names found: {}", recurring);
        return recurring;
    }

    /**
     * Returns the number of table header columns.
     */
    public int getHeaderCount() {
        return tableHeaders.size();
    }

    /**
     * Checks if the table is displayed on the page.
     */
    public boolean isTableVisible() {
        return isDisplayed(dreamsTable);
    }
}
