package com.example.repair;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClientDataRepeatImportTest {

    @Test
    void reportsFromTwoLoadsMustMatch() throws Exception {

        ClientDataLoader loader = new ClientDataLoader();
        ClientDataReportWriter writer = new ClientDataReportWriter();

        Path source = Path.of(
                "C:/Users/SIMPI/Downloads/SAS_PLANS_19NOV.csv"
        );

        Path report1 = Path.of("backend/target/load1.csv");
        Path report2 = Path.of("backend/target/load2.csv");

        var rows = loader.readRows(source);

        List<ClientDataRowReport> firstReport =
                loader.classifyRows(rows);

        writer.writeReport(firstReport, report1);

        // Simulate second load of the same source file
        var secondRows = loader.readRows(source);

        List<ClientDataRowReport> secondReport =
                loader.classifyRows(secondRows);

        writer.writeReport(secondReport, report2);

        assertEquals(rows.size(), secondRows.size());
        assertEquals(
                Files.readString(report1),
                Files.readString(report2)
        );

        long leftOut = firstReport.stream()
                .filter(r -> r.status().name().equals("LEFT_OUT"))
                .count();

        long loaded = firstReport.stream()
                .filter(r -> r.status().name().equals("LOADED"))
                .count();

        long corrected = firstReport.stream()
                .filter(r -> r.status().name().equals("CORRECTED"))
                .count();

        assertEquals(rows.size() - leftOut, loaded + corrected);

        System.out.println("Source rows: " + rows.size());
        System.out.println("Loaded + Corrected: " + (loaded + corrected));
        System.out.println("Left out: " + leftOut);
        System.out.println("Reports identical: " +
                Files.readString(report1).equals(Files.readString(report2)));
    }
}