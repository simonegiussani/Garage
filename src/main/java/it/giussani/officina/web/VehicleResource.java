package it.giussani.officina.web;

import it.giussani.officina.persistence.model.Vehicle;
import it.giussani.officina.persistence.model.Visit;
import it.giussani.officina.service.ErrorType;
import it.giussani.officina.service.Result;
import it.giussani.officina.service.VehicleService;
import it.giussani.officina.service.VisitService;
import it.giussani.officina.web.mapper.ErrorMapper;
import it.giussani.officina.web.mapper.VehicleMapper;
import it.giussani.officina.web.mapper.VisitMapper;
import it.giussani.officina.web.model.NewVehicleRequest;
import it.giussani.officina.web.model.VehicleDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import org.hibernate.exception.ConstraintViolationException;

import java.util.List;

@Path("/vehicles")
public class VehicleResource {

    private final VehicleService vehicleService;
    private final VisitService visitService;
    private final VehicleMapper vehicleMapper;
    private final VisitMapper visitMapper;
    private final ErrorMapper errorMapper;

    public VehicleResource(VehicleService vehicleService, VisitService visitService,
                           VehicleMapper vehicleMapper, VisitMapper visitMapper, ErrorMapper errorMapper) {
        this.vehicleService = vehicleService;
        this.visitService = visitService;
        this.vehicleMapper = vehicleMapper;
        this.visitMapper = visitMapper;
        this.errorMapper = errorMapper;
    }

    @GET
    public List<VehicleDTO> findAll() {
        return vehicleMapper.toDTOList(vehicleService.findAll());
    }

    @POST
    public Response create(@NotNull @Valid NewVehicleRequest data) {
        Result<Vehicle> result;
        try {
            result = vehicleService.create(data.licensePlate(), data.brand(), data.model(), data.ownerId());
        } catch (ConstraintViolationException e) {
            // two equal requests at the same time: the database refuses the second one
            return errorMapper.toResponse(ErrorType.CONFLICT, "License plate already registered");
        }
        if (!result.ok()) {
            return errorMapper.toResponse(result);
        }
        return Response.status(Response.Status.CREATED).entity(vehicleMapper.toDTO(result.data())).build();
    }

    @GET
    @Path("/{licensePlate}/history")
    public Response findHistory(@PathParam("licensePlate") String licensePlate) {
        Result<List<Visit>> result = visitService.findHistory(licensePlate);
        if (!result.ok()) {
            return errorMapper.toResponse(result);
        }
        return Response.ok(visitMapper.toDTOList(result.data())).build();
    }
}
