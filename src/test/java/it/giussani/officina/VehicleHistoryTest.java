package it.giussani.officina;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.Map;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;

@QuarkusTest
class VehicleHistoryTest extends ApiTestBase {

    @Test
    void listsOnlyTheVisitsOfTheVehicleFromTheMostRecent() throws SQLException {
        createOwner("RSSMRA80A01F205X").statusCode(201);
        createVehicle("AB123CD", 1).statusCode(201);
        createVehicle("EF456GH", 1).statusCode(201);
        insertCollectedVisit(1, "2026-01-10 09:00+01", "2026-01-12 18:00+01");
        insertCollectedVisit(1, "2026-03-10 09:00+01", "2026-03-11 18:00+01");
        post("/visits", Map.of("licensePlate", "AB123CD")).statusCode(201);

        get("/vehicles/ab123cd/history").statusCode(200).body("id", contains(3, 2, 1));
        get("/vehicles/EF456GH/history").statusCode(200).body("", empty());
        get("/vehicles/ZZ999ZZ/history").statusCode(404);
    }
}
