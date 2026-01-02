package com.portfoytakip.model;

public enum AssetType {
    STOCK("Hisse Senedi"),
    GOLD("Altın"),
    SILVER("Gümüş"),
    CURRENCY("Döviz"),
    OTHER("Diğer");

    private final String displayName;

    AssetType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
