package it.giussani.officina.rest;

import io.quarkus.panache.common.Sort;
import it.giussani.officina.entity.Proprietario;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/proprietari")
public class ProprietarioResource {

    public record NuovoProprietario(
            @NotNull @Pattern(regexp = "[A-Za-z0-9]{16}", message = "deve avere 16 lettere o cifre") String codiceFiscale,
            @NotBlank @Size(max = 80) String nome,
            @NotBlank @Size(max = 80) String cognome,
            @Size(max = 20) String telefono,
            @Email @Size(max = 120) String email
    ) {
    }

    @GET
    public List<Proprietario> elenco() {
        return Proprietario.listAll(Sort.by("cognome", "nome"));
    }

    @POST
    @Transactional
    public Response crea(@NotNull @Valid NuovoProprietario dati) {
        String codiceFiscale = dati.codiceFiscale().toUpperCase();
        if (Proprietario.count("codiceFiscale", codiceFiscale) > 0) {
            throw new ErroreApi(Response.Status.CONFLICT, "Codice fiscale gia' registrato");
        }

        Proprietario proprietario = new Proprietario();
        proprietario.setCodiceFiscale(codiceFiscale);
        proprietario.setNome(dati.nome());
        proprietario.setCognome(dati.cognome());
        proprietario.setTelefono(dati.telefono());
        proprietario.setEmail(dati.email());
        proprietario.persist();

        return Response.status(Response.Status.CREATED).entity(proprietario).build();
    }
}
