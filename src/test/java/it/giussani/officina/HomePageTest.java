package it.giussani.officina;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.containsString;

@QuarkusTest
class HomePageTest extends ApiTestBase {

    @Test
    void servesTheDashboard() {
        get("/").statusCode(200).contentType("text/html").body(containsString("<h1>Officina JKR</h1>"));
        get("/css/style.css").statusCode(200);
        get("/js/app.js").statusCode(200);
        get("/logo.png").statusCode(200);
        get("/favicon.svg").statusCode(200);
    }
}
