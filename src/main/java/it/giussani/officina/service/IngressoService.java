package it.giussani.officina.service;

import it.giussani.officina.persistence.model.Ingresso;
import it.giussani.officina.persistence.model.StatoLavorazione;
import it.giussani.officina.persistence.model.Veicolo;
import it.giussani.officina.persistence.repository.IngressoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;

import java.time.OffsetDateTime;
import java.util.List;

@ApplicationScoped
public class IngressoService {

    private final IngressoRepository ingressoRepository;
    private final VeicoloService veicoloService;

    public IngressoService(IngressoRepository ingressoRepository, VeicoloService veicoloService) {
        this.ingressoRepository = ingressoRepository;
        this.veicoloService = veicoloService;
    }

    public List<Ingresso> presenti() {
        return ingressoRepository.cercaPresenti();
    }

    /** Registra l'arrivo di un veicolo in officina. */
    @Transactional
    public Ingresso registra(String targa, String descrizione) {
        Veicolo veicolo = veicoloService.trova(targa);
        if (ingressoRepository.inOfficina(veicolo)) {
            throw new ErroreApi(Response.Status.CONFLICT, "Il veicolo e' gia' in officina");
        }

        Ingresso ingresso = new Ingresso();
        ingresso.setVeicolo(veicolo);
        ingresso.setStato(StatoLavorazione.ARRIVATO);
        ingresso.setDescrizione(descrizione);
        ingresso.setDataIngresso(OffsetDateTime.now());

        ingressoRepository.persist(ingresso);
        return ingresso;
    }

    /** Passa allo stato successivo e salva la data di inizio, fine o ritiro. */
    @Transactional
    public Ingresso cambiaStato(Long id, StatoLavorazione nuovoStato) {
        Ingresso ingresso = ingressoRepository.findById(id, LockModeType.PESSIMISTIC_WRITE);
        if (ingresso == null) {
            throw new ErroreApi(Response.Status.NOT_FOUND, "Ingresso non trovato");
        }
        if (!ingresso.getStato().precede(nuovoStato)) {
            throw new ErroreApi(Response.Status.CONFLICT,
                    "Non si puo' passare da " + ingresso.getStato() + " a " + nuovoStato);
        }

        ingresso.setStato(nuovoStato);
        OffsetDateTime adesso = OffsetDateTime.now();
        switch (nuovoStato) {
            case IN_LAVORAZIONE -> ingresso.setDataInizioLavorazione(adesso);
            case PRONTO -> ingresso.setDataFineLavorazione(adesso);
            case RITIRATO -> ingresso.setDataRitiro(adesso);
            default -> { }
        }
        return ingresso;
    }
}
