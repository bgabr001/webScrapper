package com.warpTech.collector.scraper;

import com.warpTech.collector.model.FieldDefinition;
import com.warpTech.collector.model.ScrapeSource;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.function.BooleanSupplier;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class ScraperEngine {

    public List<ScrapedRecord> scrape(ScrapeSource source) throws IOException {

        return scrape(source, () -> false);
    }

    public List<ScrapedRecord> scrape(
            ScrapeSource source,
            BooleanSupplier isCancelled
    ) throws IOException {

        List<ScrapedRecord> scrapedRecords = new ArrayList<>();

        checkCancelled(isCancelled);

        // Connect to the source website and download the HTML.
        Document document = Jsoup.connect(source.getStartUrl())
                .userAgent("Mozilla/5.0")
                .timeout(15000)
                .get();

        checkCancelled(isCancelled);

        // Find every HTML element that represents one record.
        Elements records = document.select(source.getRecordSelector());

        // Process each record found on the page.
        for (Element recordElement : records) {

            checkCancelled(isCancelled);

            ScrapedRecord scrapedRecord = new ScrapedRecord();

            // Keep track of required fields that are missing.
            List<String> missingRequiredFields = new ArrayList<>();

            // Extract each configured field from the record.
            for (FieldDefinition fieldDefinition : source.getFields()) {

                checkCancelled(isCancelled);

                String fieldName = fieldDefinition.getName();
                String selector = fieldDefinition.getSelector();

                String value = extractFieldValue(
                        recordElement,
                        selector,
                        fieldDefinition
                );

                // Check whether this field is required.
                if (fieldDefinition.isRequired() && value.isBlank()) {
                    missingRequiredFields.add(fieldName);
                }

                // Store the scraped value.
                scrapedRecord.addField(fieldName, value);
            }

            // If required fields were missing, mark the record as invalid.
            if (!missingRequiredFields.isEmpty()) {
                scrapedRecord.setInvalid(
                        "Missing required field(s): "
                                + String.join(", ", missingRequiredFields)
                );
            }

            scrapedRecords.add(scrapedRecord);
        }

        return scrapedRecords;
    }

    private String extractFieldValue(
            Element recordElement,
            String selector,
            FieldDefinition fieldDefinition
    ) {

        if (selector == null || selector.isBlank()) {
            return "";
        }

        // Allow multiple fallback selectors separated by ||
        String[] selectors = selector.split("\\|\\|");

        for (String possibleSelector : selectors) {

            String cleanedSelector = possibleSelector.trim();

            if (cleanedSelector.isBlank()) {
                continue;
            }

            Element fieldElement =
                    recordElement.selectFirst(cleanedSelector);

            if (fieldElement != null) {

                String rawValue =
                        fieldElement.text().trim();

                String processedValue =
                        processFieldValue(
                                rawValue,
                                fieldDefinition
                        );

                // Stop as soon as one selector produces a value.
                if (!processedValue.isBlank()) {
                    return processedValue;
                }
            }
        }

        // None of the selectors found a usable value.
        return "";
    }

    private void checkCancelled(BooleanSupplier isCancelled) {

        if (isCancelled.getAsBoolean()
                || Thread.currentThread().isInterrupted()) {

            throw new CancellationException("Scraping cancelled");
        }
    }

    private String processFieldValue(
            String rawValue,
            FieldDefinition field
    ) {

        if (rawValue == null) {
            return "";
        }

        String value = rawValue.trim();

        if (field.getType() == null) {
            return value;
        }

        switch (field.getType()) {

            case TEXT:
                return value;

            case NUMBER:
                return processNumber(value);

            case PHONE:
                return processPhone(value);

            case EMAIL:
                return processEmail(value);

            case URL:
                return processUrl(value);

            case DATE:
                return processDate(value);

            case BOOLEAN:
                return processBoolean(value);

            default:
                return value;
        }
    }

    private String processNumber(String value) {

        if (value.isBlank()) {
            return "";
        }

        String cleaned =
                value.replace(",", "")
                        .replace("$", "")
                        .trim();

        try {
            Double.parseDouble(cleaned);
            return cleaned;

        } catch (NumberFormatException exception) {
            return "";
        }
    }

    private String processBoolean(String value) {

        if (value.isBlank()) {
            return "";
        }

        String normalized =
                value.trim().toLowerCase();

        switch (normalized) {

            case "true":
            case "yes":
            case "y":
            case "1":
            case "on":
                return "true";

            case "false":
            case "no":
            case "n":
            case "0":
            case "off":
                return "false";

            default:
                return "";
        }
    }

    private String processDate(String value) {

        if (value.isBlank()) {
            return "";
        }

        try {

            LocalDate date =
                    LocalDate.parse(value);

            return date.toString();

        } catch (DateTimeParseException exception) {
            return "";
        }
    }

    private String processPhone(String value) {

        if (value.isBlank()) {
            return "";
        }

        String digits =
                value.replaceAll(
                        "[^0-9]",
                        ""
                );

        if (digits.length() == 10) {

            return String.format(
                    "(%s) %s-%s",
                    digits.substring(0, 3),
                    digits.substring(3, 6),
                    digits.substring(6)
            );
        }

        if (
                digits.length() == 11
                        && digits.startsWith("1")
        ) {

            return String.format(
                    "(%s) %s-%s",
                    digits.substring(1, 4),
                    digits.substring(4, 7),
                    digits.substring(7)
            );
        }

        return "";
    }

    private String processEmail(String value) {

        if (value.isBlank()) {
            return "";
        }

        String cleaned =
                value.trim()
                        .toLowerCase();

        if (
                cleaned.matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
                )
        ) {
            return cleaned;
        }

        return "";
    }

    private String processUrl(String value) {

        if (value.isBlank()) {
            return "";
        }

        String cleaned =
                value.trim();

        if (
                cleaned.startsWith("http://")
                        || cleaned.startsWith("https://")
        ) {
            return cleaned;
        }

        return "";
    }
}