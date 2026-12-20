package it.giussani.officina.web;

import it.giussani.officina.persistence.model.Ingresso;
import it.giussani.officina.service.IngressoService;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;

import java.util.List;

@Path("/veicoli/presenti")
public class VeicoliPresentiResource {

    private final IngressoService ingressoService;

    public VeicoliPresentiResource(IngressoService ingressoService) {
        this.ingressoService = ingressoService;
    }

    /** Veicoli in officina adesso, con proprietario, stato e date. */
    @GET
    public List<Ingresso> presenti() {
        return ingressoService.presenti();
    }
}
