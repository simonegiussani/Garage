package it.giussani.officina.web;

import it.giussani.officina.persistence.model.Vehicle;
import it.giussani.officina.service.VehicleService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/vehicles")
public class VehicleResource {

    private final VehicleService vehicleService;

    public VehicleResource(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    public record NewVehicle(
            @NotBlank @Size(max = 10) String licensePlate,
            @NotBlank @Size(max = 50) String brand,
            @NotBlank @Size(max = 50) String model,
            @NotNull Long ownerId
    ) {
    }

    @GET
    public List<Vehicle> findAll() {
        return vehicleService.findAll();
    }

    @POST
    public Response create(@NotNull @Valid NewVehicle data) {
        Vehicle vehicle = vehicleService.create(data.licensePlate(), data.brand(), data.model(), data.ownerId());
        return Response.status(Response.Status.CREATED).entity(vehicle).build();
    }
}
