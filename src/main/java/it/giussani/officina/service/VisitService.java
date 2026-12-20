package it.giussani.officina.service;

import it.giussani.officina.persistence.model.Vehicle;
import it.giussani.officina.persistence.model.Visit;
import it.giussani.officina.persistence.model.VisitStatus;
import it.giussani.officina.persistence.repository.VisitRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;

import java.time.OffsetDateTime;
import java.util.List;

@ApplicationScoped
public class VisitService {

    private final VisitRepository visitRepository;
    private final VehicleService vehicleService;

    public VisitService(VisitRepository visitRepository, VehicleService vehicleService) {
        this.visitRepository = visitRepository;
        this.vehicleService = vehicleService;
    }

    public List<Visit> findPresent() {
        return visitRepository.findPresent();
    }

    /** Registers the arrival of a vehicle in the garage. */
    @Transactional
    public Visit register(String licensePlate, String description) {
        Vehicle vehicle = vehicleService.getByLicensePlate(licensePlate);
        if (visitRepository.isInGarage(vehicle)) {
            throw new ApiException(Response.Status.CONFLICT, "The vehicle is already in the garage");
        }

        Visit visit = new Visit();
        visit.setVehicle(vehicle);
        visit.setStatus(VisitStatus.ARRIVED);
        visit.setDescription(description);
        visit.setArrivedAt(OffsetDateTime.now());

        visitRepository.persist(visit);
        return visit;
    }

    /** Moves to the next status and saves the start, finish or collection date. */
    @Transactional
    public Visit changeStatus(Long id, VisitStatus newStatus) {
        Visit visit = visitRepository.findById(id, LockModeType.PESSIMISTIC_WRITE);
        if (visit == null) {
            throw new ApiException(Response.Status.NOT_FOUND, "Visit not found");
        }
        if (!visit.getStatus().precedes(newStatus)) {
            throw new ApiException(Response.Status.CONFLICT,
                    "Cannot move from " + visit.getStatus() + " to " + newStatus);
        }

        visit.setStatus(newStatus);
        OffsetDateTime now = OffsetDateTime.now();
        switch (newStatus) {
            case IN_PROGRESS -> visit.setStartedAt(now);
            case READY -> visit.setFinishedAt(now);
            case COLLECTED -> visit.setCollectedAt(now);
            default -> { }
        }
        return visit;
    }
}
