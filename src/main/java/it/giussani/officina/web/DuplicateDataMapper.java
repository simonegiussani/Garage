package it.giussani.officina.web;

import it.giussani.officina.service.ApiException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.hibernate.exception.ConstraintViolationException;
import org.jboss.logging.Logger;

import java.util.Map;

/**
 * The services check for duplicates before saving, but two requests at the same time can both pass the check.
 * In that case the database refuses the second one, and the client gets the same 409 error of the services.
 */
@Provider
public class DuplicateDataMapper implements ExceptionMapper<ConstraintViolationException> {

    private static final Logger LOG = Logger.getLogger(DuplicateDataMapper.class);

    private static final Map<String, String> MESSAGES = Map.of(
            "owner_tax_code_key", "Tax code already registered",
            "vehicle_license_plate_key", "License plate already registered",
            "visit_one_open_per_vehicle", "The vehicle is already in the garage"
    );

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        String constraint = String.valueOf(exception.getConstraintName());
        if (MESSAGES.containsKey(constraint)) {
            return new ApiException(Response.Status.CONFLICT, MESSAGES.get(constraint)).getResponse();
        }
        LOG.error("Data refused by the database", exception);
        return new ApiException(Response.Status.INTERNAL_SERVER_ERROR, "Unexpected error").getResponse();
    }
}
