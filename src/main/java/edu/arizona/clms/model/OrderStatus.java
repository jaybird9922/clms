/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.model;

/** Result status from the Oct 1 note (pending, completed, validated), plus collected. */
public enum OrderStatus {
    PENDING("Pending"),
    COLLECTED("Collected"),
    COMPLETED("Completed"),
    VALIDATED("Validated");

    private final String displayName;

    OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
