package it.giussani.officina.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import it.giussani.officina.persistence.model.Proprietario;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ProprietarioRepository implements PanacheRepositoryBase<Proprietario, Long> {

    public Proprietario cercaPerCodiceFiscale(String codiceFiscale) {
        return find("codiceFiscale", codiceFiscale).firstResult();
    }
}
