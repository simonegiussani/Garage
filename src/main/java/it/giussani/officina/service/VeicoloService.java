package it.giussani.officina.service;

import io.quarkus.panache.common.Sort;
import it.giussani.officina.persistence.model.Proprietario;
import it.giussani.officina.persistence.model.Veicolo;
import it.giussani.officina.persistence.repository.ProprietarioRepository;
import it.giussani.officina.persistence.repository.VeicoloRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;

import java.util.List;

@ApplicationScoped
public class VeicoloService {

    private final VeicoloRepository veicoloRepository;
    private final ProprietarioRepository proprietarioRepository;

    public VeicoloService(VeicoloRepository veicoloRepository, ProprietarioRepository proprietarioRepository) {
        this.veicoloRepository = veicoloRepository;
        this.proprietarioRepository = proprietarioRepository;
    }

    public List<Veicolo> elenco() {
        return veicoloRepository.listAll(Sort.by("targa"));
    }

    /** Restituisce il veicolo con questa targa, oppure un errore 404. */
    public Veicolo trova(String targa) {
        Veicolo veicolo = veicoloRepository.cercaPerTarga(normalizzaTarga(targa));
        if (veicolo == null) {
            throw new ErroreApi(Response.Status.NOT_FOUND, "Veicolo non trovato");
        }
        return veicolo;
    }

    @Transactional
    public Veicolo crea(String targa, String marca, String modello, Long proprietarioId) {
        String targaNormalizzata = normalizzaTarga(targa);
        if (veicoloRepository.cercaPerTarga(targaNormalizzata) != null) {
            throw new ErroreApi(Response.Status.CONFLICT, "Targa gia' registrata");
        }
        Proprietario proprietario = proprietarioRepository.findById(proprietarioId);
        if (proprietario == null) {
            throw new ErroreApi(Response.Status.NOT_FOUND, "Proprietario non trovato");
        }

        Veicolo veicolo = new Veicolo();
        veicolo.setTarga(targaNormalizzata);
        veicolo.setMarca(marca);
        veicolo.setModello(modello);
        veicolo.setProprietario(proprietario);

        veicoloRepository.persist(veicolo);
        return veicolo;
    }

    /** Le targhe sono salvate in maiuscolo e senza spazi. */
    private static String normalizzaTarga(String targa) {
        return targa.replace(" ", "").toUpperCase();
    }
}
