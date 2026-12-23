package it.giussani.officina;

import io.quarkus.test.junit.QuarkusTest;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@QuarkusTest
class ExcelExportTest extends ApiTestBase {

    @Test
    void exportsTheVehiclesInTheGarageToday() throws SQLException, IOException {
        createOwner("RSSMRA80A01F205X").statusCode(201);
        createVehicle("AB123CD", 1).statusCode(201);
        createVehicle("EF456GH", 1).statusCode(201);
        insertCollectedVisit(2, "2026-03-10 09:00+01", "2026-03-12 18:00+01");
        post("/visits", Map.of("licensePlate", "AB123CD")).statusCode(201);

        byte[] file = get("/vehicles/present/excel").statusCode(200)
                .header("Content-Disposition", containsString("filename=\"Officina JKR - Auto in officina il "))
                .extract().asByteArray();

        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(file))) {
            Sheet sheet = workbook.getSheetAt(0);
            assertEquals(1, sheet.getLastRowNum());
            assertEquals("Targa", sheet.getRow(0).getCell(0).getStringCellValue());

            Row row = sheet.getRow(1);
            assertEquals("AB123CD", row.getCell(0).getStringCellValue());
            assertEquals("Mario Rossi", row.getCell(3).getStringCellValue());
            assertEquals("Arrivato", row.getCell(6).getStringCellValue());
            assertNotNull(row.getCell(7).getLocalDateTimeCellValue());
            assertNull(row.getCell(10));
        }
    }
}
