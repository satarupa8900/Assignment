package com.dreamportal.tests;

import com.dreamportal.pages.DreamsDiaryPage;
import com.dreamportal.pages.DreamsTotalPage;
import com.dreamportal.pages.DreamsTotalPage.DreamStats;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.Arrays;
import java.util.List;

/**
 * Test class for dreams-total.html — the Dreams Summary/Stats page.
 *
 * Test Coverage:
 *  1. Summary page title and table visibility
 *  2. Good Dreams count = 6
 *  3. Bad Dreams count = 4
 *  4. Total Dreams count = 10
 *  5. Recurring Dreams count = 2
 *  6. Good + Bad = Total (consistency check)
 *  7. Verify "Flying over mountains" is a recurring dream (from diary)
 *  8. Verify "Lost in maze" is a recurring dream (from diary)
 *  9. Cross-check: diary row count matches total page's total count
 */
@Epic("Dream Portal Functional Tests")
@Feature("Dreams Total/Summary Page")
public class DreamsTotalTest extends BaseTest {

    @Test(priority = 1,
          description = "Verify dreams-total.html page loads with visible summary table")
    @Story("Page Load")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Navigates to dreams-total.html and verifies the #dreamsTotal table is displayed")
    public void testSummaryPageLoads() {
        DreamsTotalPage totalPage = new DreamsTotalPage(config.getDreamsTotalUrl());
        totalPage.open();

        Assert.assertTrue(totalPage.isTableVisible(),
                "Dreams summary table should be visible on the page.");

        String title = totalPage.getPageTitle();
        log.info("Summary page title: '{}'", title);
        Assert.assertTrue(title.toLowerCase().contains("dream"),
                "Page title should contain 'Dream'. Actual: " + title);
    }

    @Test(priority = 2,
          description = "Verify Good Dreams count is 6")
    @Story("Stats Validation")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Reads the 'Good Dreams' stat from the summary table and asserts it equals 6")
    public void testGoodDreamsCountIs6() {
        DreamsTotalPage totalPage = new DreamsTotalPage(config.getDreamsTotalUrl());
        totalPage.open();

        int actualGood = totalPage.getGoodDreamsCount();
        int expectedGood = config.getExpectedGoodDreams();

        log.info("Good Dreams — Expected: {}, Actual: {}", expectedGood, actualGood);

        Assert.assertEquals(actualGood, expectedGood,
                "Good Dreams count should be " + expectedGood + " but was " + actualGood);
    }

    @Test(priority = 3,
          description = "Verify Bad Dreams count is 4")
    @Story("Stats Validation")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Reads the 'Bad Dreams' stat from the summary table and asserts it equals 4")
    public void testBadDreamsCountIs4() {
        DreamsTotalPage totalPage = new DreamsTotalPage(config.getDreamsTotalUrl());
        totalPage.open();

        int actualBad = totalPage.getBadDreamsCount();
        int expectedBad = config.getExpectedBadDreams();

        log.info("Bad Dreams — Expected: {}, Actual: {}", expectedBad, actualBad);

        Assert.assertEquals(actualBad, expectedBad,
                "Bad Dreams count should be " + expectedBad + " but was " + actualBad);
    }

    @Test(priority = 4,
          description = "Verify Total Dreams count is 10")
    @Story("Stats Validation")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Reads the 'Total Dreams' stat from the summary table and asserts it equals 10")
    public void testTotalDreamsCountIs10() {
        DreamsTotalPage totalPage = new DreamsTotalPage(config.getDreamsTotalUrl());
        totalPage.open();

        int actualTotal = totalPage.getTotalDreamsCount();
        int expectedTotal = config.getExpectedTotalDreams();

        log.info("Total Dreams — Expected: {}, Actual: {}", expectedTotal, actualTotal);

        Assert.assertEquals(actualTotal, expectedTotal,
                "Total Dreams count should be " + expectedTotal + " but was " + actualTotal);
    }

    @Test(priority = 5,
          description = "Verify Recurring Dreams count is 2")
    @Story("Stats Validation")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Reads the 'Recurring Dreams' stat from the summary table and asserts it equals 2")
    public void testRecurringDreamsCountIs2() {
        DreamsTotalPage totalPage = new DreamsTotalPage(config.getDreamsTotalUrl());
        totalPage.open();

        int actualRecurring = totalPage.getRecurringDreamsCount();
        int expectedRecurring = config.getExpectedRecurringDreams();

        log.info("Recurring Dreams — Expected: {}, Actual: {}", expectedRecurring, actualRecurring);

        Assert.assertEquals(actualRecurring, expectedRecurring,
                "Recurring Dreams count should be " + expectedRecurring + " but was " + actualRecurring);
    }

    @Test(priority = 6,
          description = "Verify Good + Bad = Total (stats consistency)")
    @Story("Stats Consistency")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Reads all stats and asserts Good + Bad = Total as a data consistency check")
    public void testStatsMathConsistency() {
        DreamsTotalPage totalPage = new DreamsTotalPage(config.getDreamsTotalUrl());
        totalPage.open();

        DreamStats stats = totalPage.getAllStats();
        log.info("All stats: {}", stats);

        int sumGoodBad = stats.goodDreams + stats.badDreams;
        Assert.assertEquals(sumGoodBad, stats.totalDreams,
                "Good (" + stats.goodDreams + ") + Bad (" + stats.badDreams + ") should equal Total ("
                        + stats.totalDreams + "), but sum = " + sumGoodBad);
    }

    @Test(priority = 7,
          description = "Verify 'Flying over mountains' is a recurring dream")
    @Story("Recurring Dreams Validation")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Reads the dreams diary and checks 'Flying over mountains' appears more than once (recurring)")
    public void testFlyingOverMountainsIsRecurring() {
        // We read the diary page to find recurring dreams
        DreamsDiaryPage diaryPage = new DreamsDiaryPage(config.getDreamsDiaryUrl());
        diaryPage.open();

        List<String> allDreamNames = diaryPage.getAllDreamNames();
        String targetDream = "Flying over mountains";

        long count = allDreamNames.stream()
                .filter(name -> name.equalsIgnoreCase(targetDream))
                .count();

        log.info("'{}' appears {} time(s) in the diary", targetDream, count);

        Assert.assertTrue(count >= 2,
                "'" + targetDream + "' should appear at least twice to be 'recurring'. Found: " + count + " time(s).\nAll dreams: " + allDreamNames);
    }

    @Test(priority = 8,
          description = "Verify 'Lost in maze' is a recurring dream")
    @Story("Recurring Dreams Validation")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Reads the dreams diary and checks 'Lost in maze' appears more than once (recurring)")
    public void testLostInMazeIsRecurring() {
        DreamsDiaryPage diaryPage = new DreamsDiaryPage(config.getDreamsDiaryUrl());
        diaryPage.open();

        List<String> allDreamNames = diaryPage.getAllDreamNames();
        String targetDream = "Lost in maze";

        long count = allDreamNames.stream()
                .filter(name -> name.equalsIgnoreCase(targetDream))
                .count();

        log.info("'{}' appears {} time(s) in the diary", targetDream, count);

        Assert.assertTrue(count >= 2,
                "'" + targetDream + "' should appear at least twice to be 'recurring'. Found: " + count + " time(s).\nAll dreams: " + allDreamNames);
    }

    @Test(priority = 9,
          description = "Cross-check: diary entry count matches total page's Total Dreams")
    @Story("Cross-Page Consistency")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Reads the diary row count and the total page's Total Dreams stat and asserts they match")
    public void testDiaryCountMatchesTotalPageCount() {
        // Read from diary page
        DreamsDiaryPage diaryPage = new DreamsDiaryPage(config.getDreamsDiaryUrl());
        diaryPage.open();
        int diaryCount = diaryPage.getDreamCount();
        log.info("Diary page row count: {}", diaryCount);

        // Quit and restart to go to total page
        // (Both pages are opened fresh in their own test — driver is reused within one test)
        DreamsTotalPage totalPage = new DreamsTotalPage(config.getDreamsTotalUrl());
        totalPage.open();
        int totalPageCount = totalPage.getTotalDreamsCount();
        log.info("Total page Total Dreams: {}", totalPageCount);

        Assert.assertEquals(diaryCount, totalPageCount,
                "Diary row count (" + diaryCount + ") should match Total Dreams on summary page (" + totalPageCount + ")");
    }

    @Test(priority = 10,
          description = "Verify all recurring dreams from diary are in the recurring list")
    @Story("Recurring Dreams Validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Finds all recurring dream names from diary and asserts both expected recurring dreams are present")
    public void testAllExpectedRecurringDreams() {
        DreamsDiaryPage diaryPage = new DreamsDiaryPage(config.getDreamsDiaryUrl());
        diaryPage.open();

        List<String> recurringNames = diaryPage.getRecurringDreamNames();
        log.info("Recurring dreams found in diary: {}", recurringNames);

        SoftAssert softAssert = new SoftAssert();

        List<String> expectedRecurring = Arrays.asList("Flying over mountains", "Lost in maze");
        for (String expected : expectedRecurring) {
            boolean found = recurringNames.stream().anyMatch(r -> r.equalsIgnoreCase(expected));
            softAssert.assertTrue(found,
                    "Expected '" + expected + "' to be in recurring dreams list. Found: " + recurringNames);
        }

        softAssert.assertAll();
    }
}
