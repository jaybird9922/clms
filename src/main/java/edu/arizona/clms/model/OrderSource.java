/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.model;

/** How a test order reached the lab: walk-in, phoned in, or ordered online by a provider. */
public enum OrderSource {
    WALK_IN("Brought in by patient"),          // SRS 6.3.1
    PHONE("Phoned in by doctor's office"),     // SRS 6.3.2
    PROVIDER("Ordered by provider online");

    private final String displayName;

    OrderSource(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
