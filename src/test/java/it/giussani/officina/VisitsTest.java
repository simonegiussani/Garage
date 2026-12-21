package it.giussani.officina;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

@QuarkusTest
class VisitsTest extends ApiTestBase {

    @BeforeEach
    void createTestVehicle() {
        createOwner("RSSMRA80A01F205X").statusCode(201);
        createVehicle("AB123CD", 1).statusCode(201);
    }

    @Test
    void vehicleGoesThroughEveryStatus() {
        post("/visits", Map.of("licensePlate", "ab123cd", "description", "Full service"))
                .statusCode(201).body("status", is("ARRIVED")).body("arrivedAt", notNullValue());

        changeStatus("ACCEPTED").statusCode(200).body("startedAt", nullValue());
        changeStatus("IN_PROGRESS").statusCode(200).body("startedAt", notNullValue());
        changeStatus("READY").statusCode(200).body("finishedAt", notNullValue());

        get("/vehicles/present").statusCode(200)
                .body("vehicle.licensePlate", contains("AB123CD"))
                .body("vehicle.owner.lastName", contains("Rossi"))
                .body("status", contains("READY"));

        changeStatus("COLLECTED").statusCode(200).body("collectedAt", notNullValue());
        get("/vehicles/present").statusCode(200).body("", empty());
    }

    @Test
    void vehicleCanComeBackAfterCollection() {
        registerVisit().statusCode(201);
        registerVisit().statusCode(409);

        for (String status : new String[]{"ACCEPTED", "IN_PROGRESS", "READY", "COLLECTED"}) {
            changeStatus(status).statusCode(200);
        }
        registerVisit().statusCode(201).body("id", is(2));
    }

    @Test
    void vehicleCanGoBackToAcceptedUntilItIsCollected() {
        registerVisit().statusCode(201);
        changeStatus("ACCEPTED").statusCode(200);
        changeStatus("IN_PROGRESS").statusCode(200);
        changeStatus("ACCEPTED").statusCode(200).body("startedAt", nullValue());

        changeStatus("IN_PROGRESS").statusCode(200);
        changeStatus("READY").statusCode(200);
        changeStatus("ACCEPTED").statusCode(200)
                .body("status", is("ACCEPTED")).body("startedAt", nullValue()).body("finishedAt", nullValue());

        for (String status : new String[]{"IN_PROGRESS", "READY", "COLLECTED"}) {
            changeStatus(status).statusCode(200);
        }
        changeStatus("ACCEPTED").statusCode(409);
    }

    @Test
    void rejectsInvalidRequests() {
        post("/visits", Map.of("licensePlate", "ZZ999ZZ")).statusCode(404);
        registerVisit().statusCode(201);

        changeStatus("READY").statusCode(409).body("error", is("Cannot move from ARRIVED to READY"));
        changeStatus("ARRIVED").statusCode(409);
        changeStatus("BROKEN").statusCode(400);
        put("/visits/99/status", Map.of("status", "ACCEPTED")).statusCode(404);
    }

    private static ValidatableResponse registerVisit() {
        return post("/visits", Map.of("licensePlate", "AB123CD"));
    }

    private static ValidatableResponse changeStatus(String status) {
        return put("/visits/1/status", Map.of("status", status));
    }
}
