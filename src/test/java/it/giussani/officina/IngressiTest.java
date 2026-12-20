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
class IngressiTest extends ApiTestBase {

    @BeforeEach
    void creaVeicoloDiProva() {
        creaProprietario("RSSMRA80A01F205X").statusCode(201);
        creaVeicolo("AB123CD", 1).statusCode(201);
    }

    @Test
    void ilVeicoloPassaPerTuttiGliStati() {
        post("/ingressi", Map.of("targa", "ab123cd", "descrizione", "Tagliando"))
                .statusCode(201).body("stato", is("ARRIVATO")).body("dataIngresso", notNullValue());

        cambiaStato("ACCETTATO").statusCode(200).body("dataInizioLavorazione", nullValue());
        cambiaStato("IN_LAVORAZIONE").statusCode(200).body("dataInizioLavorazione", notNullValue());
        cambiaStato("PRONTO").statusCode(200).body("dataFineLavorazione", notNullValue());

        get("/veicoli/presenti").statusCode(200)
                .body("veicolo.targa", contains("AB123CD"))
                .body("veicolo.proprietario.cognome", contains("Rossi"))
                .body("stato", contains("PRONTO"));

        cambiaStato("RITIRATO").statusCode(200).body("dataRitiro", notNullValue());
        get("/veicoli/presenti").statusCode(200).body("", empty());
    }

    @Test
    void ilVeicoloPuoTornareDopoIlRitiro() {
        registraIngresso().statusCode(201);
        registraIngresso().statusCode(409);

        for (String stato : new String[]{"ACCETTATO", "IN_LAVORAZIONE", "PRONTO", "RITIRATO"}) {
            cambiaStato(stato).statusCode(200);
        }
        registraIngresso().statusCode(201).body("id", is(2));
    }

    @Test
    void rifiutaRichiesteNonValide() {
        post("/ingressi", Map.of("targa", "ZZ999ZZ")).statusCode(404);
        registraIngresso().statusCode(201);

        cambiaStato("PRONTO").statusCode(409).body("errore", is("Non si puo' passare da ARRIVATO a PRONTO"));
        cambiaStato("ARRIVATO").statusCode(409);
        cambiaStato("ROTTO").statusCode(400);
        put("/ingressi/99/stato", Map.of("stato", "ACCETTATO")).statusCode(404);
    }

    private static ValidatableResponse registraIngresso() {
        return post("/ingressi", Map.of("targa", "AB123CD"));
    }

    private static ValidatableResponse cambiaStato(String stato) {
        return put("/ingressi/1/stato", Map.of("stato", stato));
    }
}
