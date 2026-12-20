package it.giussani.officina;

import io.agroal.api.AgroalDataSource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@QuarkusTest
class DatabaseSchemaTest {

    private static final String CHECK_VIOLATION = "23514";
    private static final String UNIQUE_VIOLATION = "23505";

    @Inject
    AgroalDataSource dataSource;

    @BeforeEach
    void prepareVehicle() throws SQLException {
        execute("truncate visit, vehicle, owner restart identity cascade");
        execute("insert into owner (tax_code, first_name, last_name) values ('RSSMRA80A01F205X', 'Mario', 'Rossi')");
        execute("insert into vehicle (license_plate, brand, model, owner_id) values ('AB123CD', 'Fiat', 'Panda', 1)");
    }

    @Test
    void vehicleCanOnlyComeBackAfterCollection() throws SQLException {
        execute("insert into visit (vehicle_id) values (1)");
        assertSqlError(UNIQUE_VIOLATION, "insert into visit (vehicle_id) values (1)");

        execute("update visit set status = 'COLLECTED', collected_at = now()");
        assertDoesNotThrow(() -> execute("insert into visit (vehicle_id) values (1)"));
    }

    @Test
    void inconsistentStatusesAndDatesAreRejected() {
        assertSqlError(CHECK_VIOLATION, "insert into visit (vehicle_id, status) values (1, 'BROKEN')");
        assertSqlError(CHECK_VIOLATION, "insert into visit (vehicle_id, status) values (1, 'COLLECTED')");
        assertSqlError(CHECK_VIOLATION, "insert into visit (vehicle_id, finished_at) values (1, now())");
        assertSqlError(CHECK_VIOLATION, "insert into visit (vehicle_id, started_at) values (1, now() - interval '1 day')");
    }

    private void assertSqlError(String code, String sql) {
        assertEquals(code, assertThrows(SQLException.class, () -> execute(sql)).getSQLState());
    }

    private void execute(String sql) throws SQLException {
        try (var connection = dataSource.getConnection(); var statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }
}
