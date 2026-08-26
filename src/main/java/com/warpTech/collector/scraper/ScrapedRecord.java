package com.warpTech.collector.scraper;

import java.util.LinkedHashMap;
import java.util.Map;

public class ScrapedRecord {

    private final Map<String, String> fields;

    private boolean valid;
    private String validationError;

    public ScrapedRecord() {
        this.fields = new LinkedHashMap<>();
        this.valid = true;
        this.validationError = "";
    }

    public void addField(String name, String value) {
        fields.put(name, value);
    }

    public String getField(String name) {
        return fields.get(name);
    }

    public Map<String, String> getFields() {
        return fields;
    }

    public boolean hasField(String name) {
        return fields.containsKey(name);
    }

    public boolean isValid() {
        return valid;
    }

    public void setInvalid(String validationError) {
        this.valid = false;
        this.validationError = validationError;
    }

    public String getValidationError() {
        return validationError;
    }

    @Override
    public String toString() {

        if (valid) {
            return fields.toString();
        }

        return fields
                + " [INVALID: "
                + validationError
                + "]";
    }
}