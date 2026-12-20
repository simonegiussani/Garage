package it.giussani.officina.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import it.giussani.officina.persistence.model.Ingresso;
import it.giussani.officina.persistence.model.Veicolo;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class IngressoRepository implements PanacheRepositoryBase<Ingresso, Long> {

    /** Un veicolo e' in officina finche' non viene ritirato. */
    public List<Ingresso> cercaPresenti() {
        return list("""
                from Ingresso i
                join fetch i.veicolo v
                join fetch v.proprietario
                where i.dataRitiro is null
                order by i.dataIngresso
                """);
    }

    public boolean inOfficina(Veicolo veicolo) {
        return count("veicolo = ?1 and dataRitiro is null", veicolo) > 0;
    }
}
