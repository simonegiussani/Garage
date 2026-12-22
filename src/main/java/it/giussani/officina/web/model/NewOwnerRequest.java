package it.giussani.officina.web.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** PostgreSQL cannot store the invisible character \x00, so it is refused in every text. */
public record NewOwnerRequest(
        @NotNull @Pattern(regexp = "[A-Za-z0-9]{16}", message = "must be 16 letters or digits") String taxCode,
        @NotBlank @Size(max = 80) @Pattern(regexp = "[^\\x00]*") String firstName,
        @NotBlank @Size(max = 80) @Pattern(regexp = "[^\\x00]*") String lastName,
        @Size(max = 20) @Pattern(regexp = "[^\\x00]*") String phone,
        @Email @Size(max = 120) String email
) {
}
