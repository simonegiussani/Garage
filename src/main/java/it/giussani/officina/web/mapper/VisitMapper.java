package it.giussani.officina.web.mapper;

import it.giussani.officina.persistence.model.Visit;
import it.giussani.officina.web.model.VisitDTO;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class VisitMapper {

    private final VehicleMapper vehicleMapper;

    public VisitMapper(VehicleMapper vehicleMapper) {
        this.vehicleMapper = vehicleMapper;
    }

    public VisitDTO toDTO(Visit visit) {
        return new VisitDTO(
                visit.getId(),
                vehicleMapper.toDTO(visit.getVehicle()),
                visit.getStatus(),
                visit.getDescription(),
                visit.getArrivedAt(),
                visit.getStartedAt(),
                visit.getFinishedAt(),
                visit.getCollectedAt());
    }

    public List<VisitDTO> toDTOList(List<Visit> visits) {
        return visits.stream().map(this::toDTO).toList();
    }
}
