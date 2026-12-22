package it.giussani.officina;

import io.quarkus.test.junit.QuarkusTest;
import it.giussani.officina.service.VisitService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;

@QuarkusTest
class VehiclesByDayTest extends ApiTestBase {

    @BeforeEach
    void createTestVehicle() {
        createOwner("RSSMRA80A01F205X").statusCode(201);
        createVehicle("AB123CD", 1).statusCode(201);
    }

    @Test
    void includesArrivalAndCollectionDays() throws SQLException {
        // just after midnight and just before midnight, Italian time
        insertCollectedVisit(1, "2026-03-10 00:30+01", "2026-03-12 23:30+01");

        get("/vehicles/present?date=2026-03-09").statusCode(200).body("", empty());
        get("/vehicles/present?date=2026-03-10").body("vehicle.licensePlate", contains("AB123CD"));
        get("/vehicles/present?date=2026-03-11").body("vehicle.licensePlate", contains("AB123CD"));
        get("/vehicles/present?date=2026-03-12").body("vehicle.licensePlate", contains("AB123CD"));
        get("/vehicles/present?date=2026-03-13").body("", empty());
    }

    @Test
    void includesVehiclesNotYetCollected() {
        post("/visits", Map.of("licensePlate", "AB123CD")).statusCode(201);

        get("/vehicles/present?date=" + LocalDate.now(VisitService.ZONE))
                .statusCode(200).body("vehicle.licensePlate", contains("AB123CD"));
    }

    @Test
    void rejectsInvalidAndFutureDates() {
        get("/vehicles/present?date=10-03-2026").statusCode(400);
        get("/vehicles/present?date=2999-01-01").statusCode(400);
        get("/vehicles/present?date=-9999-01-01").statusCode(400);
    }
}
