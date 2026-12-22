package it.giussani.officina.web.mapper;

import it.giussani.officina.service.ErrorType;
import it.giussani.officina.service.Result;
import it.giussani.officina.web.model.ErrorDTO;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/** Turns the error of a service into an HTTP response with the right code and {"error": "..."}. */
@ApplicationScoped
public class ErrorMapper {

    public Response toResponse(Result<?> result) {
        return toResponse(result.errorType(), result.errorMessage());
    }

    public Response toResponse(ErrorType errorType, String errorMessage) {
        Response.Status status = switch (errorType) {
            case INVALID -> Response.Status.BAD_REQUEST;
            case NOT_FOUND -> Response.Status.NOT_FOUND;
            case CONFLICT -> Response.Status.CONFLICT;
        };
        return Response.status(status).type(MediaType.APPLICATION_JSON).entity(new ErrorDTO(errorMessage)).build();
    }
}
