package it.giussani.officina;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.is;

@QuarkusTest
class ProprietariVeicoliTest extends ApiTestBase {

    private static final String CODICE_FISCALE = "RSSMRA80A01F205X";

    @Test
    void registraProprietarioEVeicolo() {
        creaProprietario(CODICE_FISCALE.toLowerCase()).statusCode(201).body("codiceFiscale", is(CODICE_FISCALE));
        creaVeicolo("ab 123 cd", 1).statusCode(201).body("targa", is("AB123CD")).body("proprietario.cognome", is("Rossi"));

        get("/proprietari").statusCode(200).body("codiceFiscale", contains(CODICE_FISCALE));
        get("/veicoli").statusCode(200).body("targa", contains("AB123CD"));
    }

    @Test
    void rifiutaDoppioniEDatiNonValidi() {
        creaProprietario(CODICE_FISCALE).statusCode(201);
        creaProprietario(CODICE_FISCALE).statusCode(409);
        creaProprietario("CORTO").statusCode(400);

        creaVeicolo("AB123CD", 1).statusCode(201);
        creaVeicolo("ab123cd", 1).statusCode(409);
        creaVeicolo("", 1).statusCode(400);
        creaVeicolo("EF456GH", 99).statusCode(404);
    }
}
