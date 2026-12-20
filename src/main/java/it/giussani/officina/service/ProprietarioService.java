package it.giussani.officina.service;

import io.quarkus.panache.common.Sort;
import it.giussani.officina.persistence.model.Proprietario;
import it.giussani.officina.persistence.repository.ProprietarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;

import java.util.List;

@ApplicationScoped
public class ProprietarioService {

    private final ProprietarioRepository proprietarioRepository;

    public ProprietarioService(ProprietarioRepository proprietarioRepository) {
        this.proprietarioRepository = proprietarioRepository;
    }

    public List<Proprietario> elenco() {
        return proprietarioRepository.listAll(Sort.by("cognome", "nome"));
    }

    @Transactional
    public Proprietario crea(String codiceFiscale, String nome, String cognome, String telefono, String email) {
        String codiceFiscaleMaiuscolo = codiceFiscale.toUpperCase();
        if (proprietarioRepository.cercaPerCodiceFiscale(codiceFiscaleMaiuscolo) != null) {
            throw new ErroreApi(Response.Status.CONFLICT, "Codice fiscale gia' registrato");
        }

        Proprietario proprietario = new Proprietario();
        proprietario.setCodiceFiscale(codiceFiscaleMaiuscolo);
        proprietario.setNome(nome);
        proprietario.setCognome(cognome);
        proprietario.setTelefono(telefono);
        proprietario.setEmail(email);

        proprietarioRepository.persist(proprietario);
        return proprietario;
    }
}
