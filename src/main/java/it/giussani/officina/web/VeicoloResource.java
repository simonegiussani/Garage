package it.giussani.officina.web;

import it.giussani.officina.persistence.model.Veicolo;
import it.giussani.officina.service.VeicoloService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/veicoli")
public class VeicoloResource {

    private final VeicoloService veicoloService;

    public VeicoloResource(VeicoloService veicoloService) {
        this.veicoloService = veicoloService;
    }

    public record NuovoVeicolo(
            @NotBlank @Size(max = 10) String targa,
            @NotBlank @Size(max = 50) String marca,
            @NotBlank @Size(max = 50) String modello,
            @NotNull Long proprietarioId
    ) {
    }

    @GET
    public List<Veicolo> elenco() {
        return veicoloService.elenco();
    }

    @POST
    public Response crea(@NotNull @Valid NuovoVeicolo dati) {
        Veicolo veicolo = veicoloService.crea(dati.targa(), dati.marca(), dati.modello(), dati.proprietarioId());
        return Response.status(Response.Status.CREATED).entity(veicolo).build();
    }
}
