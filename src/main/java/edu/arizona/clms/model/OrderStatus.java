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
