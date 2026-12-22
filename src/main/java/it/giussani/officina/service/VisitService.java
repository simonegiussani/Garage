package it.giussani.officina.service;

import it.giussani.officina.persistence.model.Vehicle;
import it.giussani.officina.persistence.model.Visit;
import it.giussani.officina.persistence.model.VisitStatus;
import it.giussani.officina.persistence.repository.VisitRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

@ApplicationScoped
public class VisitService {

    /** Days start and end at midnight in Italy, whatever the time zone of the server. */
    public static final ZoneId ZONE = ZoneId.of("Europe/Rome");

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
        visit.setDescription(description == null || description.isBlank() ? null : description.strip());
        visit.setArrivedAt(OffsetDateTime.now());

        visitRepository.persist(visit);
        return visit;
    }

    /** Changes the status and saves the start, finish or collection date. Going back to ACCEPTED clears the work dates. */
    @Transactional
    public Visit changeStatus(Long id, VisitStatus newStatus) {
        Visit visit = visitRepository.findById(id, LockModeType.PESSIMISTIC_WRITE);
        if (visit == null) {
            throw new ApiException(Response.Status.NOT_FOUND, "Visit not found");
        }
        if (!visit.getStatus().canMoveTo(newStatus)) {
            throw new ApiException(Response.Status.CONFLICT,
                    "Cannot move from " + visit.getStatus() + " to " + newStatus);
        }

        visit.setStatus(newStatus);
        OffsetDateTime now = OffsetDateTime.now();
        switch (newStatus) {
            case ACCEPTED -> {
                visit.setStartedAt(null);
                visit.setFinishedAt(null);
            }
            case IN_PROGRESS -> visit.setStartedAt(now);
            case READY -> visit.setFinishedAt(now);
            case COLLECTED -> visit.setCollectedAt(now);
            default -> { }
        }
        return visit;
    }

    /** Every time the vehicle has been in the garage, including now. */
    public List<Visit> findHistory(String licensePlate) {
        return visitRepository.findHistory(vehicleService.getByLicensePlate(licensePlate));
    }

    public List<Visit> findToday() {
        return findByDay(LocalDate.now(ZONE));
    }

    /** Vehicles that were in the garage for at least part of the day. */
    public List<Visit> findByDay(LocalDate day) {
        if (day.isAfter(LocalDate.now(ZONE))) {
            throw new ApiException(Response.Status.BAD_REQUEST, "The date cannot be in the future");
        }
        return visitRepository.findBetween(
                day.atStartOfDay(ZONE).toOffsetDateTime(),
                day.plusDays(1).atStartOfDay(ZONE).toOffsetDateTime());
    }
}
