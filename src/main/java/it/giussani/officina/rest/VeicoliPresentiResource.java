package it.giussani.officina.rest;

import it.giussani.officina.entity.Ingresso;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;

import java.util.List;

@Path("/veicoli/presenti")
public class VeicoliPresentiResource {

    /** Veicoli in officina adesso, con proprietario, stato e date. */
    @GET
    public List<Ingresso> presenti() {
        return Ingresso.presenti();
    }
}
