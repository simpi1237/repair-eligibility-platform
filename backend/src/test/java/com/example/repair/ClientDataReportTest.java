package com.example.repair;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

class ClientDataReportTest {

    @Test
    void shouldGenerateClientDataRowReport() throws Exception {

        String filePath = System.getProperty("client.data.file");

        Assumptions.assumeTrue(
                filePath != null && !filePath.isBlank(),
                "Client data file path not provided"
        );

        Path inputPath = Path.of(filePath);

        ClientDataLoader loader = new ClientDataLoader();

        List<ClientDataLoader.ClientDataRow> rows =
                loader.readRows(inputPath);

        List<ClientDataRowReport> reports =
                loader.classifyRows(rows);

        ClientDataReportWriter writer =
                new ClientDataReportWriter();

        Path outputPath = Path.of(
                "target",
                "client-data-row-report.csv"
        );

        writer.writeReport(reports, outputPath);

        long loaded = reports.stream()
                .filter(r -> r.status() ==
                        ClientDataRowReport.Status.LOADED)
                .count();

        long corrected = reports.stream()
                .filter(r -> r.status() ==
                        ClientDataRowReport.Status.CORRECTED)
                .count();

        long leftOut = reports.stream()
                .filter(r -> r.status() ==
                        ClientDataRowReport.Status.LEFT_OUT)
                .count();

        assertEquals(rows.size(), reports.size());
        assertEquals(rows.size(), loaded + corrected + leftOut);

        System.out.println("Total rows: " + rows.size());
        System.out.println("LOADED: " + loaded);
        System.out.println("CORRECTED: " + corrected);
        System.out.println("LEFT_OUT: " + leftOut);
        System.out.println("Report file: " +
                outputPath.toAbsolutePath());
    }
}