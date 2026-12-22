package it.giussani.officina.web;

import it.giussani.officina.persistence.model.Visit;
import it.giussani.officina.persistence.model.VisitStatus;
import it.giussani.officina.service.VisitService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;

@Path("/visits")
public class VisitResource {

    private final VisitService visitService;

    public VisitResource(VisitService visitService) {
        this.visitService = visitService;
    }

    public record NewVisit(@NotBlank String licensePlate, @Size(max = 500) String description) {
    }

    public record StatusChange(@NotNull VisitStatus status) {
    }

    @POST
    public Response register(@NotNull @Valid NewVisit data) {
        Visit visit = visitService.register(data.licensePlate(), data.description());
        return Response.status(Response.Status.CREATED).entity(visit).build();
    }

    @PUT
    @Path("/{id}/status")
    public Visit changeStatus(@PathParam("id") Long id, @NotNull @Valid StatusChange data) {
        return visitService.changeStatus(id, data.status());
    }
}
