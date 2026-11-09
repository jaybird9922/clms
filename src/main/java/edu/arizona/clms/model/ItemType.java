package edu.arizona.clms.model;

public enum ItemType {
    REAGENT("Reagent"),
    TEST_KIT("Test Kit"),
    CONSUMABLE("Consumable");

    private final String displayName;

    ItemType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
