package it.giussani.officina.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import it.giussani.officina.persistence.model.Vehicle;
import it.giussani.officina.persistence.model.Visit;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class VisitRepository implements PanacheRepositoryBase<Visit, Long> {

    /** A vehicle is in the garage until it is collected. */
    public List<Visit> findPresent() {
        return list("""
                from Visit visit
                join fetch visit.vehicle vehicle
                join fetch vehicle.owner
                where visit.collectedAt is null
                order by visit.arrivedAt
                """);
    }

    public boolean isInGarage(Vehicle vehicle) {
        return count("vehicle = ?1 and collectedAt is null", vehicle) > 0;
    }
}
