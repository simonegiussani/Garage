package it.giussani.officina.web.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record NewVisitRequest(
        @NotBlank String licensePlate,
        @Size(max = 500) @Pattern(regexp = "[^\\x00]*") String description
) {
}
