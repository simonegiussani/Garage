package it.giussani.officina.web;

import it.giussani.officina.persistence.model.Visit;
import it.giussani.officina.service.ErrorType;
import it.giussani.officina.service.Result;
import it.giussani.officina.service.VisitService;
import it.giussani.officina.web.mapper.ErrorMapper;
import it.giussani.officina.web.mapper.VisitMapper;
import it.giussani.officina.web.model.NewVisitRequest;
import it.giussani.officina.web.model.StatusChangeRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import org.hibernate.exception.ConstraintViolationException;

@Path("/visits")
public class VisitResource {

    private final VisitService visitService;
    private final VisitMapper visitMapper;
    private final ErrorMapper errorMapper;

    public VisitResource(VisitService visitService, VisitMapper visitMapper, ErrorMapper errorMapper) {
        this.visitService = visitService;
        this.visitMapper = visitMapper;
        this.errorMapper = errorMapper;
    }

    @POST
    public Response register(@NotNull @Valid NewVisitRequest data) {
        Result<Visit> result;
        try {
            result = visitService.register(data.licensePlate(), data.description());
        } catch (ConstraintViolationException e) {
            // two equal requests at the same time: the database refuses the second one
            return errorMapper.toResponse(ErrorType.CONFLICT, "The vehicle is already in the garage");
        }
        if (!result.ok()) {
            return errorMapper.toResponse(result);
        }
        return Response.status(Response.Status.CREATED).entity(visitMapper.toDTO(result.data())).build();
    }

    @PUT
    @Path("/{id}/status")
    public Response changeStatus(@PathParam("id") Long id, @NotNull @Valid StatusChangeRequest data) {
        Result<Visit> result = visitService.changeStatus(id, data.status());
        if (!result.ok()) {
            return errorMapper.toResponse(result);
        }
        return Response.ok(visitMapper.toDTO(result.data())).build();
    }
}
