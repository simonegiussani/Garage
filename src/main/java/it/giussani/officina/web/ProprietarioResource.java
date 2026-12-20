package it.giussani.officina.web;

import it.giussani.officina.persistence.model.Proprietario;
import it.giussani.officina.service.ProprietarioService;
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

    private final ProprietarioService proprietarioService;

    public ProprietarioResource(ProprietarioService proprietarioService) {
        this.proprietarioService = proprietarioService;
    }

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
        return proprietarioService.elenco();
    }

    @POST
    public Response crea(@NotNull @Valid NuovoProprietario dati) {
        Proprietario proprietario = proprietarioService.crea(
                dati.codiceFiscale(), dati.nome(), dati.cognome(), dati.telefono(), dati.email());
        return Response.status(Response.Status.CREATED).entity(proprietario).build();
    }
}
