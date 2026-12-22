package it.giussani.officina.web.model;

import it.giussani.officina.persistence.model.VisitStatus;
import jakarta.validation.constraints.NotNull;

public record StatusChangeRequest(@NotNull VisitStatus status) {
}
