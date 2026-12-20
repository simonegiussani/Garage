package it.giussani.officina.persistence.model;

/** Statuses are in order: a vehicle can only move to the next one. */
public enum VisitStatus {
    ARRIVED,
    ACCEPTED,
    IN_PROGRESS,
    READY,
    COLLECTED;

    public boolean precedes(VisitStatus other) {
        return other.ordinal() == ordinal() + 1;
    }
}
