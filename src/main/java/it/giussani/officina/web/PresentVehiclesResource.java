package it.giussani.officina.web;

import it.giussani.officina.persistence.model.Visit;
import it.giussani.officina.service.VisitService;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;

import java.util.List;

@Path("/vehicles/present")
public class PresentVehiclesResource {

    private final VisitService visitService;

    public PresentVehiclesResource(VisitService visitService) {
        this.visitService = visitService;
    }

    /** Vehicles in the garage right now, with owner, status and dates. */
    @GET
    public List<Visit> findPresent() {
        return visitService.findPresent();
    }
}
