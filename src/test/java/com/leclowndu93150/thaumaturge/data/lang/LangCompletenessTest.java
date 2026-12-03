package com.leclowndu93150.thaumaturge.data.lang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Keeps every shipped locale in step with {@code en_us.json}. Minecraft falls back to English for a missing key, so a
 * gap here is invisible in game until a translator looks for the string; this test makes the gap visible in the build.
 * A locale that defines a key English does not is just as much a defect - nothing can ever display it.
 */
final class LangCompletenessTest {

    private static final String ENGLISH = "en_us.json";

    @Test
    void everyLocaleDefinesExactlyTheEnglishKeys() throws IOException {
        Path lang = Path.of(System.getProperty("thaumaturge.testResourceRoot", "src/main/resources"))
                .resolve("assets/thaumaturge/lang");
        assertTrue(Files.isDirectory(lang), "Language directory is missing: " + lang);
        JsonObject english = read(lang.resolve(ENGLISH));
        assertTrue(english.size() > 0, "en_us.json defines no keys");

        // Comparing English with itself checks the reference values without duplicating the rule.
        List<String> problems = new ArrayList<>(check(ENGLISH, english, english));
        for (Path file : localeFiles(lang)) {
            String name = file.getFileName().toString();
            if (name.equals(ENGLISH)) {
                continue;
            }
            problems.addAll(check(name, english, read(file)));
        }
        assertTrue(problems.isEmpty(), () -> "Language files are out of step with " + ENGLISH + ":\n - "
                + String.join("\n - ", problems));
    }

    @Test
    void theCheckerReportsMissingExtraBlankAndNonStringValues() {
        JsonObject english = new JsonObject();
        english.addProperty("a.one", "One");
        english.addProperty("a.two", "Two");
        english.addProperty("a.three", "Three");
        english.addProperty("a.four", "Four");
        JsonObject locale = new JsonObject();
        locale.addProperty("a.one", "Eins");
        locale.addProperty("a.two", " ");
        locale.addProperty("a.three", 3);
        locale.addProperty("a.extra", "Extra");

        List<String> problems = check("de_de.json", english, locale);
        assertEquals(4, problems.size(), () -> String.join("\n - ", problems));
        assertTrue(problems.stream().anyMatch(problem -> problem.contains("a.four") && problem.contains("missing")));
        assertTrue(problems.stream().anyMatch(problem -> problem.contains("a.extra") && problem.contains("en_us does not")));
        assertTrue(problems.stream().anyMatch(problem -> problem.contains("a.two") && problem.contains("empty string")));
        assertTrue(problems.stream().anyMatch(problem -> problem.contains("a.three") && problem.contains("non-string")));
    }

    /**
     * Compares one locale against the reference. Split out from the test above so the failure mode itself is exercised
     * by {@link #theCheckerReportsMissingExtraBlankAndNonStringValues()} instead of only being trusted.
     */
    static List<String> check(String name, JsonObject english, JsonObject locale) {
        List<String> problems = new ArrayList<>();
        List<String> missing = english.keySet().stream()
                .filter(key -> !locale.has(key))
                .sorted()
                .toList();
        List<String> extra = locale.keySet().stream()
                .filter(key -> !english.has(key))
                .sorted()
                .toList();
        if (!missing.isEmpty()) {
            problems.add(name + " is missing " + missing.size() + " key(s): " + sample(missing));
        }
        if (!extra.isEmpty()) {
            problems.add(name + " defines " + extra.size() + " key(s) en_us does not: " + sample(extra));
        }
        for (String key : locale.keySet()) {
            if (!english.has(key)) {
                continue;
            }
            JsonElement value = locale.get(key);
            if (!isText(value)) {
                problems.add(name + " translates " + key + " with a non-string value");
            } else if (value.getAsString().isBlank()) {
                problems.add(name + " translates " + key + " with an empty string");
            }
        }
        return problems;
    }

    private static boolean isText(JsonElement value) {
        return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString();
    }

    private static List<Path> localeFiles(Path lang) throws IOException {
        try (Stream<Path> files = Files.list(lang)) {
            return files.filter(path -> path.getFileName().toString().endsWith(".json"))
                    .sorted()
                    .toList();
        }
    }

    private static JsonObject read(Path file) throws IOException {
        JsonElement parsed = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
        assertTrue(parsed.isJsonObject(), file + " is not a JSON object");
        return parsed.getAsJsonObject();
    }

    private static String sample(List<String> keys) {
        int shown = Math.min(keys.size(), 8);
        String joined = String.join(", ", keys.subList(0, shown));
        return keys.size() > shown ? joined + ", ..." : joined;
    }
}
