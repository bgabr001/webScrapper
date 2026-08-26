package com.warpTech.collector.model;

public class FieldDefinition {
    private String name;
    private String selector;
    private FieldType type;
    private boolean required;

    public FieldDefinition() {
        this.type = FieldType.TEXT;
    }

    public FieldDefinition(String name,
                           String selector,
                           FieldType type,
                           boolean required) {
        this.name = name;
        this.selector = selector;
        this.type = type == null ?
                FieldType.TEXT :
                type;
        this.required = required;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSelector() {
        return selector;
    }

    public void setSelector(String selector) {
        this.selector = selector;
    }

    public FieldType getType() {
        return type;
    }

    public void setType(FieldType type) {
        this.type = type == null
                ? FieldType.TEXT
                : type;
    }

    public boolean isRequired() {
        return required;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }

    @Override
    public String toString() {
        return name;
    }
}
