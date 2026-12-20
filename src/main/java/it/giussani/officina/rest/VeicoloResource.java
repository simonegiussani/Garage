package it.giussani.officina.rest;

import io.quarkus.panache.common.Sort;
import it.giussani.officina.entity.Proprietario;
import it.giussani.officina.entity.Veicolo;
import jakarta.transaction.Transactional;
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

    public record NuovoVeicolo(
            @NotBlank @Size(max = 10) String targa,
            @NotBlank @Size(max = 50) String marca,
            @NotBlank @Size(max = 50) String modello,
            @NotNull Long proprietarioId
    ) {
    }

    @GET
    public List<Veicolo> elenco() {
        return Veicolo.listAll(Sort.by("targa"));
    }

    @POST
    @Transactional
    public Response crea(@NotNull @Valid NuovoVeicolo dati) {
        if (Veicolo.cercaPerTarga(dati.targa()) != null) {
            throw new ErroreApi(Response.Status.CONFLICT, "Targa gia' registrata");
        }
        Proprietario proprietario = Proprietario.findById(dati.proprietarioId());
        if (proprietario == null) {
            throw new ErroreApi(Response.Status.NOT_FOUND, "Proprietario non trovato");
        }

        Veicolo veicolo = new Veicolo();
        veicolo.setTarga(Veicolo.normalizzaTarga(dati.targa()));
        veicolo.setMarca(dati.marca());
        veicolo.setModello(dati.modello());
        veicolo.setProprietario(proprietario);
        veicolo.persist();

        return Response.status(Response.Status.CREATED).entity(veicolo).build();
    }
}
