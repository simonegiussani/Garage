package it.giussani.officina;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.is;

@QuarkusTest
class OwnersVehiclesTest extends ApiTestBase {

    private static final String TAX_CODE = "RSSMRA80A01F205X";

    @Test
    void registersOwnerAndVehicle() {
        createOwner(TAX_CODE.toLowerCase()).statusCode(201).body("taxCode", is(TAX_CODE));
        createVehicle("ab 123 cd", 1).statusCode(201).body("licensePlate", is("AB123CD")).body("owner.lastName", is("Rossi"));

        get("/owners").statusCode(200).body("taxCode", contains(TAX_CODE));
        get("/vehicles").statusCode(200).body("licensePlate", contains("AB123CD"));
    }

    @Test
    void rejectsDuplicatesAndInvalidData() {
        createOwner(TAX_CODE).statusCode(201);
        createOwner(TAX_CODE).statusCode(409);
        createOwner("SHORT").statusCode(400);

        createVehicle("AB123CD", 1).statusCode(201);
        createVehicle("ab123cd", 1).statusCode(409);
        createVehicle("", 1).statusCode(400);
        createVehicle("EF456GH", 99).statusCode(404);
    }

    @Test
    void acceptsOnlyLettersDigitsAndSpacesInLicensePlates() {
        createOwner(TAX_CODE).statusCode(201);
        createVehicle("AB/12?#", 1).statusCode(400);
        createVehicle("AB\t123CD", 1).statusCode(400);
        createVehicle("ab 123 cd", 1).statusCode(201).body("licensePlate", is("AB123CD"));
    }

    @Test
    void rejectsTextsTheDatabaseCannotStore() {
        post("/owners", Map.of("taxCode", TAX_CODE, "firstName", "Ma\0rio", "lastName", "Rossi")).statusCode(400);
        createOwner(TAX_CODE).statusCode(201);
        post("/vehicles", Map.of("licensePlate", "AB123CD", "brand", "Fi\0at", "model", "Panda", "ownerId", 1)).statusCode(400);
        createVehicle("AB123CD", 1).statusCode(201);
        post("/visits", Map.of("licensePlate", "AB123CD", "description", "Oil\0")).statusCode(400);
        get("/vehicles/ZZ%00/history").statusCode(404);
    }

    @Test
    void removesSpacesAroundNames() {
        post("/owners", Map.of("taxCode", TAX_CODE, "firstName", "  Mario ", "lastName", " Rossi  "))
                .statusCode(201).body("firstName", is("Mario")).body("lastName", is("Rossi"));
    }
}
