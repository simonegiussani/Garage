package it.giussani.officina.service;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

/** Errore restituito al client come {"errore": "..."}. */
public class ErroreApi extends WebApplicationException {

    public ErroreApi(Response.Status stato, String messaggio) {
        super(messaggio, Response.status(stato)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("errore", messaggio))
                .build());
    }
}
