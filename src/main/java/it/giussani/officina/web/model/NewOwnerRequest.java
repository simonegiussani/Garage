package it.giussani.officina.web.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record NewOwnerRequest(
        @NotNull @Pattern(regexp = "[A-Za-z0-9]{16}", message = "must be 16 letters or digits") String taxCode,
        @NotBlank @Size(max = 80) String firstName,
        @NotBlank @Size(max = 80) String lastName,
        @Size(max = 20) String phone,
        @Email @Size(max = 120) String email
) {
}
