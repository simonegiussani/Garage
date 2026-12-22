package it.giussani.officina.web.mapper;

import it.giussani.officina.persistence.model.Vehicle;
import it.giussani.officina.web.model.VehicleDTO;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class VehicleMapper {

    private final OwnerMapper ownerMapper;

    public VehicleMapper(OwnerMapper ownerMapper) {
        this.ownerMapper = ownerMapper;
    }

    public VehicleDTO toDTO(Vehicle vehicle) {
        return new VehicleDTO(
                vehicle.getId(),
                vehicle.getLicensePlate(),
                vehicle.getBrand(),
                vehicle.getModel(),
                ownerMapper.toDTO(vehicle.getOwner()));
    }

    public List<VehicleDTO> toDTOList(List<Vehicle> vehicles) {
        return vehicles.stream().map(this::toDTO).toList();
    }
}
