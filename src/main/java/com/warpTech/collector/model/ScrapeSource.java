package com.warpTech.collector.model;

import java.util.ArrayList;
import java.util.List;

public class ScrapeSource {
    private String name;
    private String startUrl;
    private String recordSelector;

    private List<FieldDefinition> fields;

    public ScrapeSource(
            String name,
            String startUrl,
            String recordSelector
    ) {
        this.name = name;
        this.startUrl = startUrl;
        this.recordSelector = recordSelector;
        this.fields = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStartUrl() {
        return startUrl;
    }

    public void setStartUrl(String startUrl) {
        this.startUrl = startUrl;
    }

    public String getRecordSelector() {
        return recordSelector;
    }

    public void setRecordSelector(String recordSelector) {
        this.recordSelector = recordSelector;
    }

    public List<FieldDefinition> getFields() {
        return fields;
    }

    public void setFields(List<FieldDefinition> fields) {
        this.fields = fields;
    }

    public void addField(FieldDefinition field) {
        this.fields.add(field);
    }

    public void removeField(FieldDefinition field) {
        this.fields.remove(field);
    }

    @Override
    public String toString() {
        return name;
    }
}