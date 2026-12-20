package it.giussani.officina.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import it.giussani.officina.persistence.model.Veicolo;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class VeicoloRepository implements PanacheRepositoryBase<Veicolo, Long> {

    public Veicolo cercaPerTarga(String targa) {
        return find("targa", targa).firstResult();
    }
}
