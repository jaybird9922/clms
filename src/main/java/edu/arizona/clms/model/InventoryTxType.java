/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.model;

/** Kinds of inventory transaction recorded in the stock history. */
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
