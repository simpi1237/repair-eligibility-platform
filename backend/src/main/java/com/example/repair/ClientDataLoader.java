package com.example.repair;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

@Component
public class ClientDataLoader {

    public record ClientDataRow(
            long rowNumber,
            Map<String, String> values
    ) {}

    // Read CSV rows without saving to database
    public List<ClientDataRow> readRows(Path filePath)
            throws IOException {

        List<ClientDataRow> rows = new ArrayList<>();

        try (
                var reader = Files.newBufferedReader(
                        filePath,
                        StandardCharsets.UTF_8
                );

                CSVParser parser = CSVFormat.DEFAULT.builder()
                        .setHeader()
                        .setSkipHeaderRecord(true)
                        .build()
                        .parse(reader)
        ) {
            for (CSVRecord record : parser) {

                Map<String, String> values =
                        new LinkedHashMap<>(record.toMap());

                rows.add(new ClientDataRow(
                        record.getRecordNumber() + 1,
                        values
                ));
            }
        }

        return rows;
    }

    public long countRows(Path filePath) throws IOException {
        return readRows(filePath).size();
    }

    // Classify each CSV row
    public List<ClientDataRowReport> classifyRows(
            List<ClientDataRow> rows) {

        List<ClientDataRowReport> reports = new ArrayList<>();

        Set<String> seenPlanNumbers = new HashSet<>();

        for (ClientDataRow row : rows) {

            Map<String, String> values = row.values();

            String planNumber = clean(values.get("PLAN_NO"));
            String invoiceValue = clean(values.get("INVOICE_VAL"));
            String planType = clean(values.get("PLAN_TYPE"));

            // Missing plan number
            if (planNumber.isBlank()) {
                reports.add(new ClientDataRowReport(
                        row.rowNumber(),
                        planNumber,
                        ClientDataRowReport.Status.LEFT_OUT,
                        "Missing PLAN_NO"
                ));
                continue;
            }

            // Duplicate plan number
            if (!seenPlanNumbers.add(planNumber)) {
                reports.add(new ClientDataRowReport(
                        row.rowNumber(),
                        planNumber,
                        ClientDataRowReport.Status.LEFT_OUT,
                        "Duplicate PLAN_NO"
                ));
                continue;
            }

            // Missing invoice amount
            if (invoiceValue.isBlank()) {
                reports.add(new ClientDataRowReport(
                        row.rowNumber(),
                        planNumber,
                        ClientDataRowReport.Status.LEFT_OUT,
                        "Missing INVOICE_VAL"
                ));
                continue;
            }

            BigDecimal amount;

            try {
                amount = new BigDecimal(
                        invoiceValue
                                .replace(",", "")
                                .replace("Rs.", "")
                                .replace("Rs", "")
                                .trim()
                );

            } catch (NumberFormatException ex) {

                reports.add(new ClientDataRowReport(
                        row.rowNumber(),
                        planNumber,
                        ClientDataRowReport.Status.LEFT_OUT,
                        "Invalid INVOICE_VAL format"
                ));
                continue;
            }

            // Zero or negative amount
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                reports.add(new ClientDataRowReport(
                        row.rowNumber(),
                        planNumber,
                        ClientDataRowReport.Status.LEFT_OUT,
                        "INVOICE_VAL must be greater than zero"
                ));
                continue;
            }

            // Normalize plan type
            String normalizedType = normalizePlanType(planType);

            if (normalizedType == null) {

                reports.add(new ClientDataRowReport(
                        row.rowNumber(),
                        planNumber,
                        ClientDataRowReport.Status.LEFT_OUT,
                        "Unrecognised PLAN_TYPE: " + planType
                ));
                continue;
            }

            // Corrected row
            if (!normalizedType.equalsIgnoreCase(planType)) {

                reports.add(new ClientDataRowReport(
                        row.rowNumber(),
                        planNumber,
                        ClientDataRowReport.Status.CORRECTED,
                        "PLAN_TYPE normalized from "
                                + planType + " to " + normalizedType
                ));

            } else {

                // Valid row
                reports.add(new ClientDataRowReport(
                        row.rowNumber(),
                        planNumber,
                        ClientDataRowReport.Status.LOADED,
                        "Valid row"
                ));
            }
        }

        return reports;
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private String normalizePlanType(String type) {

        String value = type.toUpperCase()
                .replace(" ", "")
                .replace("+", "")
                .replace("-", "")
                .replace("_", "");

        return switch (value) {

            case "EW", "EW1",
                 "EXTENDEDWARRANTY1YR",
                 "EXTENDEDWARRANTY1YEAR" -> "EW";

            case "EW2",
                 "EXTENDEDWARRANTY2YR",
                 "EXTENDEDWARRANTY2YEAR" -> "EW2";

            case "EW3", "EW3YR",
                 "EXTENDEDWARRANTY3YR",
                 "EXTENDEDWARRANTY3YEAR" -> "EW3";

            case "ADLD", "DAMAGEPROTECTION" -> "ADLD";

            case "COMBO", "EWADLD" -> "COMBO";

            default -> null;
        };
    }
}