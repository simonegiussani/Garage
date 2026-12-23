package it.giussani.officina.web;

import it.giussani.officina.persistence.model.Visit;
import it.giussani.officina.service.ErrorType;
import it.giussani.officina.service.ExcelService;
import it.giussani.officina.service.Result;
import it.giussani.officina.service.VisitService;
import it.giussani.officina.web.mapper.ErrorMapper;
import it.giussani.officina.web.mapper.VisitMapper;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

@Path("/vehicles/present")
public class PresentVehiclesResource {

    private static final String EXCEL = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    private static final DateTimeFormatter ITALIAN_DAY = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ITALIAN);

    private final VisitService visitService;
    private final ExcelService excelService;
    private final VisitMapper visitMapper;
    private final ErrorMapper errorMapper;

    public PresentVehiclesResource(VisitService visitService, ExcelService excelService,
                                   VisitMapper visitMapper, ErrorMapper errorMapper) {
        this.visitService = visitService;
        this.excelService = excelService;
        this.visitMapper = visitMapper;
        this.errorMapper = errorMapper;
    }

    /** Vehicles in the garage right now or, with ?date=yyyy-MM-dd, on that day. */
    @GET
    public Response findPresent(@QueryParam("date") String date) {
        if (date == null) {
            return Response.ok(visitMapper.toDTOList(visitService.findPresent())).build();
        }

        LocalDate day;
        try {
            day = LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            return errorMapper.toResponse(ErrorType.INVALID, "Invalid date, use yyyy-MM-dd");
        }

        Result<List<Visit>> result = visitService.findByDay(day);
        if (!result.ok()) {
            return errorMapper.toResponse(result);
        }
        return Response.ok(visitMapper.toDTOList(result.data())).build();
    }

    /** Excel file with the vehicles in the garage today, including those collected during the day. */
    @GET
    @Path("/excel")
    @Produces(EXCEL)
    public Response exportToday() {
        String today = LocalDate.now(VisitService.ZONE).format(ITALIAN_DAY);
        String fileName = "Officina JKR - Auto in officina il " + today + ".xlsx";
        return Response.ok(excelService.export(visitService.findToday()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .build();
    }
}
