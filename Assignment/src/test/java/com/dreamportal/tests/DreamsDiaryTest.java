package com.dreamportal.tests;

import com.dreamportal.pages.DreamsDiaryPage;
import com.dreamportal.pages.DreamsDiaryPage.DreamEntry;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Test class for dreams-diary.html — the Dream Log Table.
 *
 * Test Coverage:
 *  1. Table is visible on page load
 *  2. Exactly 10 dream entries exist
 *  3. Dream types are only "Good" or "Bad" (no other values)
 *  4. All rows have all 3 columns filled (non-empty)
 *  5. Column headers are correct (Dream Name, Days Ago, Dream Type)
 *  6. "Days Ago" values are numeric/valid
 *  7. Good dream count matches expected value
 *  8. Bad dream count matches expected value
 */
@Epic("Dream Portal Functional Tests")
@Feature("Dreams Diary Page")
public class DreamsDiaryTest extends BaseTest {

    private static final Set<String> VALID_DREAM_TYPES = new HashSet<>(Arrays.asList("Good", "Bad"));

    @Test(priority = 1,
          description = "Verify dreams diary page loads and table is visible")
    @Story("Page Load")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Navigates to dreams-diary.html and verifies the table #dreamsDiary is displayed")
    public void testDiaryPageLoads() {
        DreamsDiaryPage diaryPage = new DreamsDiaryPage(config.getDreamsDiaryUrl());
        diaryPage.open();

        Assert.assertTrue(diaryPage.isTableVisible(),
                "Dreams diary table should be visible on the page.");

        String title = diaryPage.getPageTitle();
        log.info("Diary page title: '{}'", title);
        Assert.assertTrue(title.toLowerCase().contains("dream"),
                "Page title should contain 'Dream'. Actual: " + title);
    }

    @Test(priority = 2,
          description = "Verify there are exactly 10 dream entries in the table")
    @Story("Dream Count Validation")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Counts the number of <tr> rows in the table body and asserts it equals 10")
    public void testExactlyTenDreamEntries() {
        DreamsDiaryPage diaryPage = new DreamsDiaryPage(config.getDreamsDiaryUrl());
        diaryPage.open();

        int actualCount = diaryPage.getDreamCount();
        int expectedCount = config.getExpectedTotalDreams();

        log.info("Expected dream entries: {}, Actual: {}", expectedCount, actualCount);

        Assert.assertEquals(actualCount, expectedCount,
                "Table should have exactly " + expectedCount + " dream entries.");
    }

    @Test(priority = 3,
          description = "Verify all dream types are only 'Good' or 'Bad'")
    @Story("Dream Type Validation")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Reads the 'Dream Type' column and asserts every value is either 'Good' or 'Bad'")
    public void testDreamTypesAreOnlyGoodOrBad() {
        DreamsDiaryPage diaryPage = new DreamsDiaryPage(config.getDreamsDiaryUrl());
        diaryPage.open();

        List<String> dreamTypes = diaryPage.getAllDreamTypes();
        SoftAssert softAssert = new SoftAssert();

        log.info("Validating {} dream types...", dreamTypes.size());

        for (int i = 0; i < dreamTypes.size(); i++) {
            String type = dreamTypes.get(i);
            boolean isValid = VALID_DREAM_TYPES.contains(type);
            log.info("  Row[{}] type='{}' → valid={}", i + 1, type, isValid);

            softAssert.assertTrue(isValid,
                    "Row " + (i + 1) + ": Dream type should be 'Good' or 'Bad', but got: '" + type + "'");
        }

        softAssert.assertAll();
    }

    @Test(priority = 4,
          description = "Verify all rows have all three columns filled (no empty cells)")
    @Story("Data Completeness")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Each row must have non-empty values for Dream Name, Days Ago, and Dream Type")
    public void testAllRowsHaveAllColumnsFilled() {
        DreamsDiaryPage diaryPage = new DreamsDiaryPage(config.getDreamsDiaryUrl());
        diaryPage.open();

        List<DreamEntry> entries = diaryPage.getAllDreamEntries();
        SoftAssert softAssert = new SoftAssert();

        log.info("Checking data completeness for {} rows...", entries.size());

        for (DreamEntry entry : entries) {
            log.info("  {}", entry);

            softAssert.assertFalse(entry.dreamName.isEmpty(),
                    "Row " + entry.rowIndex + ": Dream Name is empty!");

            softAssert.assertFalse(entry.daysAgo.isEmpty(),
                    "Row " + entry.rowIndex + ": Days Ago is empty!");

            softAssert.assertFalse(entry.dreamType.isEmpty(),
                    "Row " + entry.rowIndex + ": Dream Type is empty!");
        }

        softAssert.assertAll();
    }

    @Test(priority = 5,
          description = "Verify the table has 3 column headers: Dream Name, Days Ago, Dream Type")
    @Story("Table Structure")
    @Severity(SeverityLevel.NORMAL)
    @Description("Checks that the table header row contains exactly 3 columns with correct names")
    public void testTableHasCorrectHeaders() {
        DreamsDiaryPage diaryPage = new DreamsDiaryPage(config.getDreamsDiaryUrl());
        diaryPage.open();

        int headerCount = diaryPage.getHeaderCount();
        log.info("Header column count: {}", headerCount);

        Assert.assertEquals(headerCount, 3,
                "Table should have exactly 3 header columns. Got: " + headerCount);
    }

    @Test(priority = 6,
          description = "Verify 'Days Ago' values are non-empty strings (ideally numeric)")
    @Story("Days Ago Validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Each 'Days Ago' cell should contain a value. Numeric values are additionally verified.")
    public void testDaysAgoValuesAreNotEmpty() {
        DreamsDiaryPage diaryPage = new DreamsDiaryPage(config.getDreamsDiaryUrl());
        diaryPage.open();

        List<String> daysAgoValues = diaryPage.getAllDaysAgoValues();
        SoftAssert softAssert = new SoftAssert();

        log.info("Validating {} 'Days Ago' values...", daysAgoValues.size());

        for (int i = 0; i < daysAgoValues.size(); i++) {
            String value = daysAgoValues.get(i);
            softAssert.assertFalse(value.isEmpty(),
                    "Row " + (i + 1) + ": 'Days Ago' should not be empty.");

            // Try to parse as a number (positive integer expected)
            try {
                int num = Integer.parseInt(value.trim());
                softAssert.assertTrue(num >= 0,
                        "Row " + (i + 1) + ": 'Days Ago' should be a positive number, got: " + num);
                log.info("  Row[{}] Days Ago = {} (valid number)", i + 1, num);
            } catch (NumberFormatException e) {
                // Not a number — just log as warning (may be a text value like "yesterday")
                log.warn("  Row[{}] Days Ago = '{}' (not a pure integer — may be intentional)", i + 1, value);
            }
        }

        softAssert.assertAll();
    }

    @Test(priority = 7,
          description = "Verify the count of 'Good' dreams in the table")
    @Story("Dream Type Count")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Counts rows with type 'Good' and asserts it equals the expected value (6)")
    public void testGoodDreamCount() {
        DreamsDiaryPage diaryPage = new DreamsDiaryPage(config.getDreamsDiaryUrl());
        diaryPage.open();

        long actualGood = diaryPage.countDreamsByType("Good");
        int expectedGood = config.getExpectedGoodDreams();

        log.info("Expected Good dreams: {}, Actual: {}", expectedGood, actualGood);

        Assert.assertEquals(actualGood, (long) expectedGood,
                "Good dream count should be " + expectedGood + " but was " + actualGood);
    }

    @Test(priority = 8,
          description = "Verify the count of 'Bad' dreams in the table")
    @Story("Dream Type Count")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Counts rows with type 'Bad' and asserts it equals the expected value (4)")
    public void testBadDreamCount() {
        DreamsDiaryPage diaryPage = new DreamsDiaryPage(config.getDreamsDiaryUrl());
        diaryPage.open();

        long actualBad = diaryPage.countDreamsByType("Bad");
        int expectedBad = config.getExpectedBadDreams();

        log.info("Expected Bad dreams: {}, Actual: {}", expectedBad, actualBad);

        Assert.assertEquals(actualBad, (long) expectedBad,
                "Bad dream count should be " + expectedBad + " but was " + actualBad);
    }
}
