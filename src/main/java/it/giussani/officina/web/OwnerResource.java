package it.giussani.officina.web;

import it.giussani.officina.persistence.model.Owner;
import it.giussani.officina.service.OwnerService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/owners")
public class OwnerResource {

    private final OwnerService ownerService;

    public OwnerResource(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    public record NewOwner(
            @NotNull @Pattern(regexp = "[A-Za-z0-9]{16}", message = "must be 16 letters or digits") String taxCode,
            @NotBlank @Size(max = 80) String firstName,
            @NotBlank @Size(max = 80) String lastName,
            @Size(max = 20) String phone,
            @Email @Size(max = 120) String email
    ) {
    }

    @GET
    public List<Owner> findAll() {
        return ownerService.findAll();
    }

    @POST
    public Response create(@NotNull @Valid NewOwner data) {
        Owner owner = ownerService.create(
                data.taxCode(), data.firstName(), data.lastName(), data.phone(), data.email());
        return Response.status(Response.Status.CREATED).entity(owner).build();
    }
}
