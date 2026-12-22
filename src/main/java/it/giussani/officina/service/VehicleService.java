package it.giussani.officina.service;

import io.quarkus.panache.common.Sort;
import it.giussani.officina.persistence.model.Owner;
import it.giussani.officina.persistence.model.Vehicle;
import it.giussani.officina.persistence.repository.OwnerRepository;
import it.giussani.officina.persistence.repository.VehicleRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final OwnerRepository ownerRepository;

    public VehicleService(VehicleRepository vehicleRepository, OwnerRepository ownerRepository) {
        this.vehicleRepository = vehicleRepository;
        this.ownerRepository = ownerRepository;
    }

    public List<Vehicle> findAll() {
        return vehicleRepository.listAll(Sort.by("licensePlate"));
    }

    /** Returns the vehicle with this license plate, or null if it is not registered. */
    public Vehicle findByLicensePlate(String licensePlate) {
        return vehicleRepository.findByLicensePlate(normalizePlate(licensePlate));
    }

    @Transactional
    public Result<Vehicle> create(String licensePlate, String brand, String model, Long ownerId) {
        String normalizedPlate = normalizePlate(licensePlate);
        if (vehicleRepository.findByLicensePlate(normalizedPlate) != null) {
            return Result.error(ErrorType.CONFLICT, "License plate already registered");
        }
        Owner owner = ownerRepository.findById(ownerId);
        if (owner == null) {
            return Result.error(ErrorType.NOT_FOUND, "Owner not found");
        }

        Vehicle vehicle = new Vehicle();
        vehicle.setLicensePlate(normalizedPlate);
        vehicle.setBrand(brand.strip());
        vehicle.setModel(model.strip());
        vehicle.setOwner(owner);

        vehicleRepository.persist(vehicle);
        return Result.success(vehicle);
    }

    /** License plates are stored in upper case and without spaces or invisible \0 characters. */
    private static String normalizePlate(String licensePlate) {
        return licensePlate.replace(" ", "").replace("\0", "").toUpperCase();
    }
}
