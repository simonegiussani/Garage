package it.giussani.officina.web;

import it.giussani.officina.persistence.model.Visit;
import it.giussani.officina.service.ApiException;
import it.giussani.officina.service.ExcelService;
import it.giussani.officina.service.VisitService;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Path("/vehicles/present")
public class PresentVehiclesResource {

    private static final String EXCEL = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private final VisitService visitService;
    private final ExcelService excelService;

    public PresentVehiclesResource(VisitService visitService, ExcelService excelService) {
        this.visitService = visitService;
        this.excelService = excelService;
    }

    /** Vehicles in the garage right now or, with ?date=yyyy-MM-dd, on that day. */
    @GET
    public List<Visit> findPresent(@QueryParam("date") String date) {
        if (date == null) {
            return visitService.findPresent();
        }
        return visitService.findByDay(parseDate(date));
    }

    /** Excel file with the vehicles in the garage today, including those collected during the day. */
    @GET
    @Path("/excel")
    @Produces(EXCEL)
    public Response exportToday() {
        String fileName = "vehicles-" + LocalDate.now(VisitService.ZONE) + ".xlsx";
        return Response.ok(excelService.export(visitService.findToday()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .build();
    }

    private static LocalDate parseDate(String date) {
        try {
            return LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            throw new ApiException(Response.Status.BAD_REQUEST, "Invalid date, use yyyy-MM-dd");
        }
    }
}
