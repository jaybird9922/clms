package edu.arizona.clms.model;

public enum InventoryTxType {
    ADDED("Added"),
    RECEIVED("Received"),
    USED("Used"),
    REMOVED("Removed");

    private final String displayName;

    InventoryTxType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
