package com.warpTech.collector.model;

public enum FieldType {

    TEXT("Text"),
    NUMBER("Number"),
    PHONE("Phone"),
    EMAIL("Email"),
    URL("URL"),
    DATE("Date"),
    BOOLEAN("Boolean");

    private final String displayName;

    FieldType(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}