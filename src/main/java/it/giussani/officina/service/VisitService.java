package it.giussani.officina.service;

import it.giussani.officina.persistence.model.Vehicle;
import it.giussani.officina.persistence.model.Visit;
import it.giussani.officina.persistence.model.VisitStatus;
import it.giussani.officina.persistence.repository.VisitRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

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
    public Result<Visit> register(String licensePlate, String description) {
        Vehicle vehicle = vehicleService.findByLicensePlate(licensePlate);
        if (vehicle == null) {
            return Result.error(ErrorType.NOT_FOUND, "Vehicle not found");
        }
        if (visitRepository.isInGarage(vehicle)) {
            return Result.error(ErrorType.CONFLICT, "The vehicle is already in the garage");
        }

        Visit visit = new Visit();
        visit.setVehicle(vehicle);
        visit.setStatus(VisitStatus.ARRIVED);
        visit.setDescription(description == null || description.isBlank() ? null : description.strip());
        visit.setArrivedAt(OffsetDateTime.now());

        visitRepository.persist(visit);
        return Result.success(visit);
    }

    /** Changes the status and saves the start, finish or collection date. Going back to ACCEPTED clears the work dates. */
    @Transactional
    public Result<Visit> changeStatus(Long id, VisitStatus newStatus) {
        Visit visit = visitRepository.findById(id);
        if (visit == null) {
            return Result.error(ErrorType.NOT_FOUND, "Visit not found");
        }
        if (!visit.getStatus().canMoveTo(newStatus)) {
            return Result.error(ErrorType.CONFLICT,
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
        return Result.success(visit);
    }

    /** Every time the vehicle has been in the garage, including now. */
    public Result<List<Visit>> findHistory(String licensePlate) {
        Vehicle vehicle = vehicleService.findByLicensePlate(licensePlate);
        if (vehicle == null) {
            return Result.error(ErrorType.NOT_FOUND, "Vehicle not found");
        }
        return Result.success(visitRepository.findHistory(vehicle));
    }

    public List<Visit> findToday() {
        return findDuring(LocalDate.now(ZONE));
    }

    public Result<List<Visit>> findByDay(LocalDate day) {
        if (day.isAfter(LocalDate.now(ZONE))) {
            return Result.error(ErrorType.INVALID, "The date cannot be in the future");
        }
        if (day.getYear() < 0) {
            return Result.error(ErrorType.INVALID, "Invalid date, use yyyy-MM-dd");
        }
        return Result.success(findDuring(day));
    }

    /** Vehicles that were in the garage for at least part of the day. */
    private List<Visit> findDuring(LocalDate day) {
        return visitRepository.findBetween(
                day.atStartOfDay(ZONE).toOffsetDateTime(),
                day.plusDays(1).atStartOfDay(ZONE).toOffsetDateTime());
    }
}
