package it.giussani.officina.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import it.giussani.officina.persistence.model.Owner;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class OwnerRepository implements PanacheRepositoryBase<Owner, Long> {

    public Owner findByTaxCode(String taxCode) {
        return find("taxCode", taxCode).firstResult();
    }
}
