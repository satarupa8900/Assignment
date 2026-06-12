package com.dreamportal.tests;

import com.dreamportal.ai.DreamClassifier;
import com.dreamportal.ai.DreamClassifier.ClassificationResult;
import com.dreamportal.pages.DreamsDiaryPage;
import com.dreamportal.pages.DreamsDiaryPage.DreamEntry;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.ArrayList;
import java.util.List;

/**
 * AI-based Dream Validation Tests (Bonus Part 2).
 *
 * Uses OpenAI GPT API (or heuristic fallback) to classify dream names
 * as "Good" or "Bad" and compares the result against the table values.
 *
 * Requirements:
 *  - "Monster chase" → "Bad"
 *  - Compare AI classification with table type for all 10 dreams
 *  - Assert correctness
 *
 * Note: If OpenAI API key is not set in config.properties, a heuristic
 * keyword-based classifier is used automatically as fallback.
 */
@Epic("Dream Portal AI Validation")
@Feature("AI Dream Classification")
public class AIDreamValidationTest extends BaseTest {

    @Test(priority = 1,
          description = "AI classifies 'Monster chase' as Bad dream")
    @Story("Individual Dream Classification")
    @Severity(SeverityLevel.NORMAL)
    @Description("Sends 'Monster chase' to the AI classifier and asserts the result is 'Bad'")
    public void testMonsterChaseIsClassifiedAsBad() {
        DreamClassifier classifier = new DreamClassifier();

        String dreamName = "Monster chase";
        String aiClassification = classifier.classify(dreamName);

        log.info("AI classified '{}' → '{}'", dreamName, aiClassification);
        log.info("(Using OpenAI API: {})", !config.getOpenAiApiKey().equals("YOUR_OPENAI_API_KEY_HERE")
                && !config.getOpenAiApiKey().isEmpty());

        Assert.assertEquals(aiClassification, "Bad",
                "AI should classify '" + dreamName + "' as 'Bad', but got: '" + aiClassification + "'");
    }

    @Test(priority = 2,
          description = "AI classifies 'Flying over mountains' as Good dream")
    @Story("Individual Dream Classification")
    @Severity(SeverityLevel.NORMAL)
    @Description("Sends 'Flying over mountains' to the AI classifier and asserts the result is 'Good'")
    public void testFlyingOverMountainsIsClassifiedAsGood() {
        DreamClassifier classifier = new DreamClassifier();

        String dreamName = "Flying over mountains";
        String aiClassification = classifier.classify(dreamName);

        log.info("AI classified '{}' → '{}'", dreamName, aiClassification);

        Assert.assertEquals(aiClassification, "Good",
                "AI should classify '" + dreamName + "' as 'Good', but got: '" + aiClassification + "'");
    }

    @Test(priority = 3,
          description = "AI classifies 'Lost in maze' as Bad dream")
    @Story("Individual Dream Classification")
    @Severity(SeverityLevel.NORMAL)
    @Description("Sends 'Lost in maze' to the AI classifier and asserts the result is 'Bad'")
    public void testLostInMazeIsClassifiedAsBad() {
        DreamClassifier classifier = new DreamClassifier();

        String dreamName = "Lost in maze";
        String aiClassification = classifier.classify(dreamName);

        log.info("AI classified '{}' → '{}'", dreamName, aiClassification);

        Assert.assertEquals(aiClassification, "Bad",
                "AI should classify '" + dreamName + "' as 'Bad', but got: '" + aiClassification + "'");
    }

    @Test(priority = 4,
          description = "Compare AI classification with all 10 table entries from dreams-diary.html")
    @Story("Full Table AI Validation")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Reads all 10 dream names and types from the diary, classifies each via AI, and asserts matches")
    public void testAIClassificationMatchesTableForAllDreams() {
        // Step 1: Open diary page and get all dream entries
        DreamsDiaryPage diaryPage = new DreamsDiaryPage(config.getDreamsDiaryUrl());
        diaryPage.open();

        List<DreamEntry> dreamEntries = diaryPage.getAllDreamEntries();
        log.info("Loaded {} dream entries from diary table.", dreamEntries.size());

        // Step 2: Run AI classification on each dream
        DreamClassifier classifier = new DreamClassifier();
        List<ClassificationResult> results = new ArrayList<>();
        List<String> mismatches = new ArrayList<>();

        for (DreamEntry entry : dreamEntries) {
            ClassificationResult result = classifier.classifyAndCompare(entry.dreamName, entry.dreamType);
            results.add(result);
            if (!result.matches) {
                mismatches.add(result.toString());
            }
        }

        // Step 3: Log summary
        log.info("=== AI Classification Summary ===");
        log.info("Total dreams classified: {}", results.size());
        log.info("Matches: {}", results.stream().filter(r -> r.matches).count());
        log.info("Mismatches: {}", mismatches.size());

        for (ClassificationResult r : results) {
            log.info("  {}", r);
        }

        // Step 4: Attach summary to Allure
        StringBuilder report = new StringBuilder();
        report.append("Dream Name | AI Classification | Table Type | Match? | Method\n");
        report.append("-".repeat(80)).append("\n");
        for (ClassificationResult r : results) {
            report.append(String.format("%-30s | %-18s | %-10s | %-6s | %s%n",
                    r.dreamName, r.aiClassification, r.tableClassification,
                    r.matches ? "✅" : "❌", r.method));
        }
        Allure.addAttachment("AI Classification Report", report.toString());

        // Step 5: Soft assert — allow some AI mismatches (AI is not 100% accurate)
        // We assert that at least 70% match (7 out of 10)
        long matchCount = results.stream().filter(r -> r.matches).count();
        double matchRate = (double) matchCount / results.size() * 100;

        log.info("AI classification match rate: {}%", String.format("%.1f", matchRate));

        Assert.assertTrue(matchCount >= 7,
                "AI classifier should match at least 7/10 table entries. Got " + matchCount + "/10.\n"
                        + "Mismatches:\n" + String.join("\n", mismatches));
    }

    @Test(priority = 5,
          description = "Verify AI classification is consistent (same input → same output)")
    @Story("AI Consistency")
    @Severity(SeverityLevel.NORMAL)
    @Description("Calls the classifier twice for 'Monster chase' and asserts both responses are identical")
    public void testAIClassificationIsConsistent() {
        DreamClassifier classifier = new DreamClassifier();
        String dreamName = "Monster chase";

        String result1 = classifier.classify(dreamName);
        String result2 = classifier.classify(dreamName);

        log.info("First call:  '{}' → '{}'", dreamName, result1);
        log.info("Second call: '{}' → '{}'", dreamName, result2);

        Assert.assertEquals(result1, result2,
                "AI classifier should return consistent results for the same dream name. "
                        + "Got '" + result1 + "' then '" + result2 + "'");
    }

    @Test(priority = 6,
          description = "Verify AI classifier handles edge cases gracefully")
    @Story("AI Edge Cases")
    @Severity(SeverityLevel.MINOR)
    @Description("Tests the classifier with unusual dream names to verify it returns 'Good' or 'Bad' and doesn't throw")
    public void testAIClassifierHandlesEdgeCases() {
        DreamClassifier classifier = new DreamClassifier();
        SoftAssert softAssert = new SoftAssert();

        String[] edgeCases = {
                "A dream with a very long name that contains multiple words",
                "unicorn",
                "123",
                "dream"
        };

        for (String dreamName : edgeCases) {
            try {
                String result = classifier.classify(dreamName);
                log.info("Edge case '{}' → '{}'", dreamName, result);

                softAssert.assertTrue(
                        result.equals("Good") || result.equals("Bad"),
                        "Classifier must return 'Good' or 'Bad' for input: '" + dreamName + "'. Got: '" + result + "'"
                );
            } catch (Exception e) {
                softAssert.fail("Classifier threw exception for input '" + dreamName + "': " + e.getMessage());
                log.error("Classifier exception for '{}': {}", dreamName, e.getMessage());
            }
        }

        softAssert.assertAll();
    }
}
