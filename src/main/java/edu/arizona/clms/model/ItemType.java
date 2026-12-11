/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.model;

/** Categories of inventory item: reagents, test kits and consumables. */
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
