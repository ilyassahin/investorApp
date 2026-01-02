package com.portfoytakip.model;

public enum FlowType {
    DEPOSIT("Para Girişi"),
    WITHDRAWAL("Para Çıkışı");

    private final String displayName;

    FlowType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
