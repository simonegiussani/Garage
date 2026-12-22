package it.giussani.officina.web.model;

public record VehicleDTO(Long id, String licensePlate, String brand, String model, OwnerDTO owner) {
}
