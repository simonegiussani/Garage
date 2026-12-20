package it.giussani.officina.rest;

import it.giussani.officina.entity.Ingresso;
import it.giussani.officina.entity.StatoLavorazione;
import it.giussani.officina.entity.Veicolo;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;

import java.time.OffsetDateTime;

@Path("/ingressi")
public class IngressoResource {

    public record NuovoIngresso(@NotBlank String targa, String descrizione) {
    }

    public record CambioStato(@NotNull StatoLavorazione stato) {
    }

    /** Registra l'arrivo di un veicolo in officina. */
    @POST
    @Transactional
    public Response registra(@NotNull @Valid NuovoIngresso dati) {
        Veicolo veicolo = Veicolo.cercaPerTarga(dati.targa());
        if (veicolo == null) {
            throw new ErroreApi(Response.Status.NOT_FOUND, "Veicolo non trovato");
        }
        if (Ingresso.inOfficina(veicolo)) {
            throw new ErroreApi(Response.Status.CONFLICT, "Il veicolo e' gia' in officina");
        }

        Ingresso ingresso = new Ingresso();
        ingresso.setVeicolo(veicolo);
        ingresso.setStato(StatoLavorazione.ARRIVATO);
        ingresso.setDescrizione(dati.descrizione());
        ingresso.setDataIngresso(OffsetDateTime.now());
        ingresso.persist();

        return Response.status(Response.Status.CREATED).entity(ingresso).build();
    }

    /** Passa allo stato successivo e salva la data di inizio, fine o ritiro. */
    @PUT
    @Path("/{id}/stato")
    @Transactional
    public Ingresso cambiaStato(@PathParam("id") Long id, @NotNull @Valid CambioStato dati) {
        Ingresso ingresso = Ingresso.findById(id, LockModeType.PESSIMISTIC_WRITE);
        if (ingresso == null) {
            throw new ErroreApi(Response.Status.NOT_FOUND, "Ingresso non trovato");
        }
        if (!ingresso.getStato().precede(dati.stato())) {
            throw new ErroreApi(Response.Status.CONFLICT,
                    "Non si puo' passare da " + ingresso.getStato() + " a " + dati.stato());
        }

        ingresso.setStato(dati.stato());
        OffsetDateTime adesso = OffsetDateTime.now();
        switch (dati.stato()) {
            case IN_LAVORAZIONE -> ingresso.setDataInizioLavorazione(adesso);
            case PRONTO -> ingresso.setDataFineLavorazione(adesso);
            case RITIRATO -> ingresso.setDataRitiro(adesso);
            default -> { }
        }
        return ingresso;
    }
}
