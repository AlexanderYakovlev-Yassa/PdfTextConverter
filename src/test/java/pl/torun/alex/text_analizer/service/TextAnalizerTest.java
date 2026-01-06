package pl.torun.alex.text_analizer.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TextAnalizerTest {

    private TextAnalizer textAnalizer;

    @BeforeEach
    void setUp() {
        textAnalizer = new TextAnalizer();
    }

    @Test
    void testFrequencyDictionary_withRealPdfFile() {
        // Given
        String pdfFilePath = "src/main/resources/pdf/fourth_wing.pdf";
        File pdfFile = new File(pdfFilePath);

        // Check if the file exists before running the test
        if (!pdfFile.exists()) {
            fail("Test PDF file not found at: " + pdfFilePath);
        }

        // When
        Map<String, Integer> result = textAnalizer.frequencyDictionary(pdfFilePath);

        // Then
        assertNotNull(result, "Result should not be null");
        assertFalse(result.isEmpty(), "Result should not be empty");

        // Verify that the map contains some common words
        assertTrue(result.size() > 0, "Dictionary should contain words");
    }

    @Test
    void testFrequencyDictionary_countsSameWordMultipleTimes() {
        // This test would require creating a simple test PDF
        // For now, we'll test with the real PDF and check word counts
        String pdfFilePath = "src/main/resources/pdf/fourth_wing.pdf";
        File pdfFile = new File(pdfFilePath);

        if (!pdfFile.exists()) {
            return; // Skip if file doesn't exist
        }

        // When
        Map<String, Integer> result = textAnalizer.frequencyDictionary(pdfFilePath);

        // Then
        // Verify that at least some words appear multiple times
        long wordsAppearingMultipleTimes = result.values().stream()
                .filter(count -> count > 1)
                .count();

        assertTrue(wordsAppearingMultipleTimes > 0,
                "Some words should appear multiple times in the document");
    }

    @Test
    void testFrequencyDictionary_withNonExistentFile() {
        // Given
        String nonExistentFilePath = "non_existent_file.pdf";

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            textAnalizer.frequencyDictionary(nonExistentFilePath);
        }, "Should throw RuntimeException for non-existent file");
    }

    @Test
    void testExtractText_withRealPdfFile() {
        // Given
        String pdfFilePath = "src/main/resources/pdf/fourth_wing.pdf";
        File pdfFile = new File(pdfFilePath);

        if (!pdfFile.exists()) {
            fail("Test PDF file not found at: " + pdfFilePath);
        }

        // When
        var result = textAnalizer.extractText(pdfFilePath);

        // Then
        assertNotNull(result, "Result should not be null");
        assertFalse(result.isEmpty(), "Result should contain pages");

        // Verify that each page has some content
        for (String page : result) {
            assertNotNull(page, "Page content should not be null");
        }
    }

    @Test
    void testExtractText_withNonExistentFile() {
        // Given
        String nonExistentFilePath = "non_existent_file.pdf";

        // When & Then
        assertThrows(RuntimeException.class, () ->
            textAnalizer.extractText(nonExistentFilePath),
            "Should throw RuntimeException for non-existent file");
    }

    @Test
    void testPrintToFile_withSimpleDictionary(@TempDir Path tempDir) throws IOException {
        // Given
        Map<String, Integer> dictionary = new HashMap<>();
        dictionary.put("hello", 5);
        dictionary.put("world", 3);
        dictionary.put("test", 7);
        dictionary.put("java", 2);

        Path outputFile = tempDir.resolve("output.txt");
        String outputFilePath = outputFile.toString();

        // When
        textAnalizer.printToFile(outputFilePath, dictionary);

        // Then
        assertTrue(Files.exists(outputFile), "Output file should be created");
        List<String> lines = Files.readAllLines(outputFile);

        assertEquals(4, lines.size(), "Should have 4 lines (one per word)");

        // Verify sorting: highest frequency first
        assertEquals("test: 7", lines.get(0), "First line should be 'test: 7'");
        assertEquals("hello: 5", lines.get(1), "Second line should be 'hello: 5'");
        assertEquals("world: 3", lines.get(2), "Third line should be 'world: 3'");
        assertEquals("java: 2", lines.get(3), "Fourth line should be 'java: 2'");
    }

    @Test
    void testPrintToFile_withEqualFrequencies(@TempDir Path tempDir) throws IOException {
        // Given
        Map<String, Integer> dictionary = new HashMap<>();
        dictionary.put("zebra", 5);
        dictionary.put("apple", 5);
        dictionary.put("banana", 5);

        Path outputFile = tempDir.resolve("output.txt");
        String outputFilePath = outputFile.toString();

        // When
        textAnalizer.printToFile(outputFilePath, dictionary);

        // Then
        assertTrue(Files.exists(outputFile), "Output file should be created");
        List<String> lines = Files.readAllLines(outputFile);

        assertEquals(3, lines.size(), "Should have 3 lines");

        // When frequencies are equal, words should be sorted alphabetically
        assertEquals("apple: 5", lines.get(0), "First should be 'apple' (alphabetically first)");
        assertEquals("banana: 5", lines.get(1), "Second should be 'banana'");
        assertEquals("zebra: 5", lines.get(2), "Third should be 'zebra' (alphabetically last)");
    }

    @Test
    void testPrintToFile_withEmptyDictionary(@TempDir Path tempDir) throws IOException {
        // Given
        Map<String, Integer> dictionary = new HashMap<>();
        Path outputFile = tempDir.resolve("output.txt");
        String outputFilePath = outputFile.toString();

        // When
        textAnalizer.printToFile(outputFilePath, dictionary);

        // Then
        assertTrue(Files.exists(outputFile), "Output file should be created");
        List<String> lines = Files.readAllLines(outputFile);
        assertEquals(0, lines.size(), "Should have no lines for empty dictionary");
    }

    @Test
    void testPrintToFile_withInvalidPath() {
        // Given
        Map<String, Integer> dictionary = new HashMap<>();
        dictionary.put("test", 1);
        String invalidPath = "/invalid/path/that/does/not/exist/output.txt";

        // When & Then
        assertThrows(RuntimeException.class, () ->
            textAnalizer.printToFile(invalidPath, dictionary),
            "Should throw RuntimeException for invalid file path");
    }
}

