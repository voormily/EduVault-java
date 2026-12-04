package com.eduvault.model;

/** A choice in the grant form. */
public record Option(String value, String text) {
    public String getValue() {
        return value;
    }

    public String getText() {
        return text;
    }
}
