package it.giussani.officina.web;

import it.giussani.officina.persistence.model.Visit;
import it.giussani.officina.service.ApiException;
import it.giussani.officina.service.VisitService;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Response;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Path("/vehicles/present")
public class PresentVehiclesResource {

    private final VisitService visitService;

    public PresentVehiclesResource(VisitService visitService) {
        this.visitService = visitService;
    }

    /** Vehicles in the garage right now or, with ?date=yyyy-MM-dd, on that day. */
    @GET
    public List<Visit> findPresent(@QueryParam("date") String date) {
        if (date == null) {
            return visitService.findPresent();
        }
        return visitService.findByDay(parseDate(date));
    }

    private static LocalDate parseDate(String date) {
        try {
            return LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            throw new ApiException(Response.Status.BAD_REQUEST, "Invalid date, use yyyy-MM-dd");
        }
    }
}
