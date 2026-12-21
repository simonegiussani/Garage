package it.giussani.officina.service;

import it.giussani.officina.persistence.model.Owner;
import it.giussani.officina.persistence.model.Vehicle;
import it.giussani.officina.persistence.model.Visit;
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.OffsetDateTime;
import java.util.List;

@ApplicationScoped
public class ExcelService {

    private static final String[] HEADERS = {
            "License plate", "Brand", "Model", "Owner", "Tax code", "Phone",
            "Status", "Arrived at", "Started at", "Finished at", "Collected at"
    };

    private static final int COLUMN_WIDTH = 20 * 256; // 20 characters

    /** Creates an Excel file with one row for each visit. */
    public byte[] export(List<Visit> visits) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream file = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Vehicles");
            writeHeader(workbook, sheet);

            CellStyle dateStyle = workbook.createCellStyle();
            dateStyle.setDataFormat(workbook.createDataFormat().getFormat("dd/mm/yyyy hh:mm"));
            for (int i = 0; i < visits.size(); i++) {
                writeVisit(sheet.createRow(i + 1), visits.get(i), dateStyle);
            }

            workbook.write(file);
            return file.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void writeHeader(Workbook workbook, Sheet sheet) {
        Font bold = workbook.createFont();
        bold.setBold(true);
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFont(bold);

        Row header = sheet.createRow(0);
        for (int i = 0; i < HEADERS.length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(HEADERS[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, COLUMN_WIDTH);
        }
        sheet.createFreezePane(0, 1);
    }

    private static void writeVisit(Row row, Visit visit, CellStyle dateStyle) {
        Vehicle vehicle = visit.getVehicle();
        Owner owner = vehicle.getOwner();

        row.createCell(0).setCellValue(vehicle.getLicensePlate());
        row.createCell(1).setCellValue(vehicle.getBrand());
        row.createCell(2).setCellValue(vehicle.getModel());
        row.createCell(3).setCellValue(owner.getFirstName() + " " + owner.getLastName());
        row.createCell(4).setCellValue(owner.getTaxCode());
        row.createCell(5).setCellValue(owner.getPhone());
        row.createCell(6).setCellValue(visit.getStatus().name());
        writeDate(row, 7, visit.getArrivedAt(), dateStyle);
        writeDate(row, 8, visit.getStartedAt(), dateStyle);
        writeDate(row, 9, visit.getFinishedAt(), dateStyle);
        writeDate(row, 10, visit.getCollectedAt(), dateStyle);
    }

    /** Excel has no time zones, so dates are written in Italian time. */
    private static void writeDate(Row row, int column, OffsetDateTime date, CellStyle dateStyle) {
        if (date == null) {
            return;
        }
        Cell cell = row.createCell(column);
        cell.setCellValue(date.atZoneSameInstant(VisitService.ZONE).toLocalDateTime());
        cell.setCellStyle(dateStyle);
    }
}
