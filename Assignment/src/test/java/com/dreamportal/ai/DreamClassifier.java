package com.dreamportal.ai;

import com.dreamportal.utils.ConfigManager;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import okhttp3.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * AI-based Dream Classifier using OpenAI Chat Completions API.
 *
 * Sends a dream name to GPT and asks it to classify as "Good" or "Bad".
 * Falls back to heuristic classification when API key is not configured.
 *
 * Usage:
 *   DreamClassifier classifier = new DreamClassifier();
 *   String result = classifier.classify("Flying over mountains");
 *   // "Good" or "Bad"
 */
public class DreamClassifier {

    private static final Logger log = LogManager.getLogger(DreamClassifier.class);

    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";
    private static final MediaType JSON_MEDIA_TYPE = MediaType.parse("application/json; charset=utf-8");

    private final ConfigManager config = ConfigManager.getInstance();
    private final OkHttpClient httpClient;
    private final Gson gson = new Gson();

    public DreamClassifier() {
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    // ========================================================
    // Public API
    // ========================================================

    /**
     * Classifies a dream name into "Good" or "Bad".
     * Uses OpenAI API if key is configured; otherwise uses heuristic fallback.
     *
     * @param dreamName The dream name to classify
     * @return "Good" or "Bad"
     */
    public String classify(String dreamName) {
        String apiKey = config.getOpenAiApiKey();

        if (apiKey == null || apiKey.isEmpty() || apiKey.equals("YOUR_OPENAI_API_KEY_HERE")) {
            log.warn("OpenAI API key not configured — using heuristic fallback classifier.");
            return classifyWithHeuristic(dreamName);
        }

        try {
            String result = classifyWithOpenAI(dreamName, apiKey);
            log.info("OpenAI classified '{}' → '{}'", dreamName, result);
            return result;
        } catch (Exception e) {
            log.error("OpenAI API call failed for '{}': {} — falling back to heuristic", dreamName, e.getMessage());
            return classifyWithHeuristic(dreamName);
        }
    }

    /**
     * Result object holding classification details.
     */
    public static class ClassificationResult {
        public final String dreamName;
        public final String aiClassification;
        public final String tableClassification;
        public final boolean matches;
        public final String method; // "openai" or "heuristic"

        public ClassificationResult(String dreamName, String aiClassification,
                                    String tableClassification, String method) {
            this.dreamName = dreamName;
            this.aiClassification = aiClassification;
            this.tableClassification = tableClassification;
            this.matches = aiClassification.equalsIgnoreCase(tableClassification);
            this.method = method;
        }

        @Override
        public String toString() {
            String status = matches ? "✅ MATCH" : "⚠️  MISMATCH";
            return String.format("[%s] '%s': AI=%s | Table=%s (%s)",
                    status, dreamName, aiClassification, tableClassification, method);
        }
    }

    /**
     * Classifies and compares with the table value in one step.
     */
    public ClassificationResult classifyAndCompare(String dreamName, String tableType) {
        String apiKey = config.getOpenAiApiKey();
        boolean useAI = (apiKey != null && !apiKey.isEmpty() && !apiKey.equals("YOUR_OPENAI_API_KEY_HERE"));

        String aiResult;
        String method;

        if (useAI) {
            try {
                aiResult = classifyWithOpenAI(dreamName, apiKey);
                method = "openai";
            } catch (Exception e) {
                log.error("OpenAI failed, using heuristic: {}", e.getMessage());
                aiResult = classifyWithHeuristic(dreamName);
                method = "heuristic";
            }
        } else {
            aiResult = classifyWithHeuristic(dreamName);
            method = "heuristic";
        }

        ClassificationResult result = new ClassificationResult(dreamName, aiResult, tableType, method);
        log.info("{}", result);
        return result;
    }

    // ========================================================
    // OpenAI API Implementation
    // ========================================================

    private String classifyWithOpenAI(String dreamName, String apiKey) throws IOException {
        String systemPrompt = "You are a dream analyst. When given a dream name, classify it as exactly one word: " +
                "either 'Good' or 'Bad'. " +
                "Good dreams include: flying, adventure, joy, achievement, love, peace, fantasy. " +
                "Bad dreams include: nightmares, chasing, monsters, falling, being lost, fear, violence, death. " +
                "Respond with ONLY the word 'Good' or 'Bad', nothing else.";

        String userMessage = "Classify this dream: \"" + dreamName + "\"";

        // Build request body
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", config.getOpenAiModel());
        requestBody.addProperty("max_tokens", config.getOpenAiMaxTokens());
        requestBody.addProperty("temperature", 0.0);

        JsonArray messages = new JsonArray();

        JsonObject systemMsg = new JsonObject();
        systemMsg.addProperty("role", "system");
        systemMsg.addProperty("content", systemPrompt);
        messages.add(systemMsg);

        JsonObject userMsg = new JsonObject();
        userMsg.addProperty("role", "user");
        userMsg.addProperty("content", userMessage);
        messages.add(userMsg);

        requestBody.add("messages", messages);

        RequestBody body = RequestBody.create(gson.toJson(requestBody), JSON_MEDIA_TYPE);

        Request request = new Request.Builder()
                .url(OPENAI_API_URL)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .post(body)
                .build();

        log.debug("Calling OpenAI API for dream: '{}'", dreamName);

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "No error body";
                throw new IOException("OpenAI API returned HTTP " + response.code() + ": " + errorBody);
            }

            String responseBody = response.body().string();
            JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);

            String content = jsonResponse
                    .getAsJsonArray("choices")
                    .get(0)
                    .getAsJsonObject()
                    .getAsJsonObject("message")
                    .get("content")
                    .getAsString()
                    .trim();

            log.debug("OpenAI raw response for '{}': '{}'", dreamName, content);

            // Normalize to "Good" or "Bad"
            if (content.toLowerCase().contains("good")) return "Good";
            if (content.toLowerCase().contains("bad"))  return "Bad";

            log.warn("Unexpected OpenAI response: '{}' — defaulting to heuristic", content);
            return classifyWithHeuristic(dreamName);
        }
    }

    // ========================================================
    // Heuristic Fallback Classifier
    // ========================================================

    /**
     * Rule-based fallback classifier for when OpenAI is not available.
     * Uses keyword matching on the dream name.
     */
    private String classifyWithHeuristic(String dreamName) {
        if (dreamName == null || dreamName.isEmpty()) return "Bad";

        String lower = dreamName.toLowerCase();

        // Positive / Good dream keywords
        String[] goodKeywords = {
                "fly", "flying", "float", "soar",
                "paradise", "heaven", "angel", "peace",
                "success", "win", "winner", "achieve",
                "love", "hug", "wedding", "treasure",
                "mountain", "adventure", "magic", "power",
                "unicorn", "rainbow", "star", "sunshine"
        };

        // Negative / Bad dream keywords
        String[] badKeywords = {
                "monster", "chase", "chased", "fall", "falling",
                "lost", "maze", "dark", "darkness",
                "death", "dead", "kill", "murder",
                "fire", "flood", "crash", "accident",
                "snake", "spider", "ghost", "demon",
                "late", "exam", "fail", "teeth",
                "nightmare", "scary", "horror", "trap",
                "prison", "cage", "attack", "war"
        };

        for (String kw : goodKeywords) {
            if (lower.contains(kw)) {
                log.debug("Heuristic: '{}' matched good keyword '{}'", dreamName, kw);
                return "Good";
            }
        }

        for (String kw : badKeywords) {
            if (lower.contains(kw)) {
                log.debug("Heuristic: '{}' matched bad keyword '{}'", dreamName, kw);
                return "Bad";
            }
        }

        // Default: classify as Good for neutral dreams
        log.debug("Heuristic: '{}' has no strong keywords — defaulting to 'Good'", dreamName);
        return "Good";
    }
}
