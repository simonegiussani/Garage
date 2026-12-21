package it.giussani.officina;

import io.agroal.api.AgroalDataSource;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;

import java.sql.SQLException;
import java.util.Map;

import static io.restassured.RestAssured.given;

abstract class ApiTestBase {

    @Inject
    AgroalDataSource dataSource;

    @BeforeEach
    void clearDatabase() throws SQLException {
        execute("truncate visit, vehicle, owner restart identity");
    }

    void execute(String sql) throws SQLException {
        try (var connection = dataSource.getConnection(); var statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    /** Inserts a finished stay directly in the database, because the API always uses the current date. */
    void insertCollectedVisit(int vehicleId, String arrivedAt, String collectedAt) throws SQLException {
        execute("insert into visit (vehicle_id, status, arrived_at, collected_at) values (%d, 'COLLECTED', '%s', '%s')"
                .formatted(vehicleId, arrivedAt, collectedAt));
    }

    static ValidatableResponse get(String path) {
        return given().when().get(path).then();
    }

    static ValidatableResponse post(String path, Map<String, ?> data) {
        return given().contentType(ContentType.JSON).body(data).when().post(path).then();
    }

    static ValidatableResponse put(String path, Map<String, ?> data) {
        return given().contentType(ContentType.JSON).body(data).when().put(path).then();
    }

    static ValidatableResponse createOwner(String taxCode) {
        return post("/owners", Map.of("taxCode", taxCode, "firstName", "Mario", "lastName", "Rossi"));
    }

    static ValidatableResponse createVehicle(String licensePlate, int ownerId) {
        return post("/vehicles", Map.of("licensePlate", licensePlate, "brand", "Fiat", "model", "Panda", "ownerId", ownerId));
    }
}
