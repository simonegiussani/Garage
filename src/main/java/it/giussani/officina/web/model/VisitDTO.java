package it.giussani.officina.web.model;

import it.giussani.officina.persistence.model.VisitStatus;

import java.time.OffsetDateTime;

public record VisitDTO(
        Long id,
        VehicleDTO vehicle,
        VisitStatus status,
        String description,
        OffsetDateTime arrivedAt,
        OffsetDateTime startedAt,
        OffsetDateTime finishedAt,
        OffsetDateTime collectedAt
) {
}
