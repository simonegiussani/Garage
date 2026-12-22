package it.giussani.officina;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The same request sent many times at once must succeed only once, and the others must get a clear 409 error. */
@QuarkusTest
class ConcurrentRequestsTest extends ApiTestBase {

    private static final int REQUESTS = 8;

    @Test
    void onlyOneOwnerVehicleAndVisitAreCreated() {
        assertOnlyOneIsCreated(() -> createOwner("RSSMRA80A01F205X").extract().statusCode());
        int ownerId = get("/owners").extract().path("[0].id");
        assertOnlyOneIsCreated(() -> createVehicle("AB123CD", ownerId).extract().statusCode());
        assertOnlyOneIsCreated(() -> post("/visits", Map.of("licensePlate", "AB123CD")).extract().statusCode());
    }

    private static void assertOnlyOneIsCreated(Supplier<Integer> request) {
        List<CompletableFuture<Integer>> requests = Stream.generate(() -> CompletableFuture.supplyAsync(request))
                .limit(REQUESTS).toList();
        List<Integer> codes = requests.stream().map(CompletableFuture::join).sorted().toList();

        assertEquals(201, codes.getFirst());
        assertEquals(REQUESTS - 1, codes.stream().filter(code -> code == 409).count(), "Codes: " + codes);
    }
}
