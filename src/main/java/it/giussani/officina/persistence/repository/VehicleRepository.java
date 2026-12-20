package it.giussani.officina.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import it.giussani.officina.persistence.model.Vehicle;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class VehicleRepository implements PanacheRepositoryBase<Vehicle, Long> {

    public Vehicle findByLicensePlate(String licensePlate) {
        return find("licensePlate", licensePlate).firstResult();
    }
}
