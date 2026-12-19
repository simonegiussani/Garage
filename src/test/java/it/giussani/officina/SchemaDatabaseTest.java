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
class SchemaDatabaseTest {

    private static final String VIOLAZIONE_CHECK = "23514";
    private static final String VIOLAZIONE_UNIQUE = "23505";

    @Inject
    AgroalDataSource dataSource;

    @BeforeEach
    void preparaVeicolo() throws SQLException {
        esegui("truncate ingresso, veicolo, proprietario restart identity cascade");
        esegui("insert into proprietario (codice_fiscale, nome, cognome) values ('RSSMRA80A01F205X', 'Mario', 'Rossi')");
        esegui("insert into veicolo (targa, marca, modello, proprietario_id) values ('AB123CD', 'Fiat', 'Panda', 1)");
    }

    @Test
    void unVeicoloPuoTornareSoloDopoIlRitiro() throws SQLException {
        esegui("insert into ingresso (veicolo_id) values (1)");
        assertErrore(VIOLAZIONE_UNIQUE, "insert into ingresso (veicolo_id) values (1)");

        esegui("update ingresso set stato = 'RITIRATO', data_ritiro = now()");
        assertDoesNotThrow(() -> esegui("insert into ingresso (veicolo_id) values (1)"));
    }

    @Test
    void statiEDateIncoerentiSonoRifiutati() {
        assertErrore(VIOLAZIONE_CHECK, "insert into ingresso (veicolo_id, stato) values (1, 'ROTTO')");
        assertErrore(VIOLAZIONE_CHECK, "insert into ingresso (veicolo_id, stato) values (1, 'RITIRATO')");
        assertErrore(VIOLAZIONE_CHECK, "insert into ingresso (veicolo_id, data_fine_lavorazione) values (1, now())");
        assertErrore(VIOLAZIONE_CHECK, "insert into ingresso (veicolo_id, data_inizio_lavorazione) values (1, now() - interval '1 day')");
    }

    private void assertErrore(String codice, String sql) {
        assertEquals(codice, assertThrows(SQLException.class, () -> esegui(sql)).getSQLState());
    }

    private void esegui(String sql) throws SQLException {
        try (var connessione = dataSource.getConnection(); var istruzione = connessione.createStatement()) {
            istruzione.execute(sql);
        }
    }
}
