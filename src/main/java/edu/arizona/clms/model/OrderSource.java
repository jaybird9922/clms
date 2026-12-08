package edu.arizona.clms.model;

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
