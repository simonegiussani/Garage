package it.giussani.officina.persistence.model;

/** Statuses are in order: a vehicle moves to the next one, or back to ACCEPTED until it is collected. */
public enum VisitStatus {
    ARRIVED,
    ACCEPTED,
    IN_PROGRESS,
    READY,
    COLLECTED;

    public boolean canMoveTo(VisitStatus other) {
        boolean isNext = other.ordinal() == ordinal() + 1;
        boolean isBackToAccepted = other == ACCEPTED && (this == IN_PROGRESS || this == READY);
        return isNext || isBackToAccepted;
    }
}
