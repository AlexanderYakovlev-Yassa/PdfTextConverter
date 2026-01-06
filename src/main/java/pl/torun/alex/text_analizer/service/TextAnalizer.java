package pl.torun.alex.text_analizer.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TextAnalizer {

    public Map<String, Integer> frequencyDictionary(String pdfFilePath) {

        Map<String, Integer> dictionary = new HashMap<>();

        List<String> text = extractText(pdfFilePath);

        for (String page: text) {
            // Use regex to find sequences of Unicode letters. This handles cases like "you-should"
            // by producing two matches: "you" and "should".
            Pattern pattern = Pattern.compile("\\p{L}+");
            Matcher matcher = pattern.matcher(page);
            while (matcher.find()) {
                String w = matcher.group().toLowerCase();
                if (w.isEmpty()) continue;
                dictionary.put(w, dictionary.getOrDefault(w, 0) + 1);
            }
        }

        printToFile("src/main/resources/result/Dictionary.txt", dictionary);

        return dictionary;
    }

    public List<String> extractText(String pdfFilePath) {
        List<String> text = new ArrayList<>();

        try (PDDocument document = Loader.loadPDF(new File(pdfFilePath))) {
            PDFTextStripper pdfStripper = new PDFTextStripper();

            // Extract text from each page
            for (int page = 1; page <= document.getNumberOfPages(); page++) {
                pdfStripper.setStartPage(page);
                pdfStripper.setEndPage(page);
                String pageText = pdfStripper.getText(document);
                text.add(pageText);
            }
        } catch (IOException e) {
            throw new RuntimeException("Error reading PDF file: " + pdfFilePath, e);
        }

        return text;
    }

    public void printToFile(String resultFilePath, Map<String, Integer> dictionary) {
        try {
            // Ensure parent directory exists
            File outputFile = new File(resultFilePath);
            File parentDir = outputFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                if (!parentDir.mkdirs()) {
                    throw new IOException("Could not create directories: " + parentDir.getAbsolutePath());
                }
            }

            // Write to file with proper buffering
            try (java.io.BufferedWriter writer = new java.io.BufferedWriter(new java.io.FileWriter(resultFilePath))) {
                // Sort dictionary by frequency (descending) then by word (ascending)
                dictionary.entrySet().stream()
                        .sorted((e1, e2) -> {
                            int freqCompare = e2.getValue().compareTo(e1.getValue());
                            return freqCompare != 0 ? freqCompare : e1.getKey().compareTo(e2.getKey());
                        })
                        .forEach(entry -> {
                            try {
                                writer.write(entry.getKey() + ": " + entry.getValue());
                                writer.newLine();
                            } catch (IOException e) {
                                throw new RuntimeException("Error writing entry to file", e);
                            }
                        });
                writer.flush();
            }
            System.out.println("File successfully written to: " + resultFilePath);
        } catch (IOException e) {
            throw new RuntimeException("Error writing to file: " + resultFilePath, e);
        }
    }

    public void saveAsText(String pdfFile) {
        // Extract pages from PDF
        List<String> pages = extractText(pdfFile);

        // Derive base name from provided pdfFile path and build result file path
        String baseName = new File(pdfFile).getName();
        int dot = baseName.lastIndexOf('.');
        if (dot > 0) baseName = baseName.substring(0, dot);
        String resultFilePath = "src/main/resources/result/" + baseName + ".txt";

        // Ensure result directory exists
        File outputFile = new File(resultFilePath);
        File parentDir = outputFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            if (!parentDir.mkdirs()) {
                throw new RuntimeException("Could not create directories: " + parentDir.getAbsolutePath());
            }
        }

        // Write pages to the result text file, prefixing each paragraph with a tab
        try (java.io.BufferedWriter writer = new java.io.BufferedWriter(new java.io.FileWriter(outputFile))) {
            for (int i = 0; i < pages.size(); i++) {
                String page = pages.get(i);
                if (page != null && !page.isEmpty()) {

                    // Replace newlines that come after a period with a special placeholder
                    // Then remove all other newlines, then restore the period-newlines
                    String cleanedPage = page
                            .replaceAll("\\.\\s*[\\r\\n]+", ".|NEWLINE|")  // Mark newlines after periods
                            .replaceAll("[\\r\\n]+", " ")                   // Remove all other newlines
                            .replaceAll("\\|NEWLINE\\|", "\n")              // Restore newlines after periods
//                            .replaceAll("\\s+", " ")                        // Collapse multiple spaces
                            .trim();
                    writer.write(cleanedPage);
                }
            }
            writer.flush();
        } catch (IOException e) {
            throw new RuntimeException("Error saving text file: " + resultFilePath, e);
        }

        System.out.println("Saved extracted text to: " + resultFilePath);
    }
}
