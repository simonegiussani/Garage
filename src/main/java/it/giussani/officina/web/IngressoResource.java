package it.giussani.officina.web;

import it.giussani.officina.persistence.model.Ingresso;
import it.giussani.officina.persistence.model.StatoLavorazione;
import it.giussani.officina.service.IngressoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;

@Path("/ingressi")
public class IngressoResource {

    private final IngressoService ingressoService;

    public IngressoResource(IngressoService ingressoService) {
        this.ingressoService = ingressoService;
    }

    public record NuovoIngresso(@NotBlank String targa, String descrizione) {
    }

    public record CambioStato(@NotNull StatoLavorazione stato) {
    }

    @POST
    public Response registra(@NotNull @Valid NuovoIngresso dati) {
        Ingresso ingresso = ingressoService.registra(dati.targa(), dati.descrizione());
        return Response.status(Response.Status.CREATED).entity(ingresso).build();
    }

    @PUT
    @Path("/{id}/stato")
    public Ingresso cambiaStato(@PathParam("id") Long id, @NotNull @Valid CambioStato dati) {
        return ingressoService.cambiaStato(id, dati.stato());
    }
}
