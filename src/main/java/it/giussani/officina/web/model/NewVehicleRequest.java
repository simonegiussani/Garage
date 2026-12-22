package it.giussani.officina.web.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record NewVehicleRequest(
        @NotBlank @Size(max = 10)
        @Pattern(regexp = "[A-Za-z0-9 ]*", message = "must have only letters, digits and spaces") String licensePlate,
        @NotBlank @Size(max = 50) @Pattern(regexp = "[^\\x00]*") String brand,
        @NotBlank @Size(max = 50) @Pattern(regexp = "[^\\x00]*") String model,
        @NotNull Long ownerId
) {
}
