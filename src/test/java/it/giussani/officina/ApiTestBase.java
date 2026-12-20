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
    void svuotaDatabase() throws SQLException {
        try (var connessione = dataSource.getConnection(); var istruzione = connessione.createStatement()) {
            istruzione.execute("truncate ingresso, veicolo, proprietario restart identity");
        }
    }

    static ValidatableResponse get(String percorso) {
        return given().when().get(percorso).then();
    }

    static ValidatableResponse post(String percorso, Map<String, ?> dati) {
        return given().contentType(ContentType.JSON).body(dati).when().post(percorso).then();
    }

    static ValidatableResponse put(String percorso, Map<String, ?> dati) {
        return given().contentType(ContentType.JSON).body(dati).when().put(percorso).then();
    }

    static ValidatableResponse creaProprietario(String codiceFiscale) {
        return post("/proprietari", Map.of("codiceFiscale", codiceFiscale, "nome", "Mario", "cognome", "Rossi"));
    }

    static ValidatableResponse creaVeicolo(String targa, int proprietarioId) {
        return post("/veicoli", Map.of("targa", targa, "marca", "Fiat", "modello", "Panda", "proprietarioId", proprietarioId));
    }
}
