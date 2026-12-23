
package com.example.repair;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Component;

@Component
public class ClientDataReportWriter {

    public void writeReport(
            List<ClientDataRowReport> reports,
            Path outputPath
    ) throws IOException {

        if (outputPath.getParent() != null) {
            Files.createDirectories(outputPath.getParent());
        }

        try (
                var writer = Files.newBufferedWriter(
                        outputPath,
                        StandardCharsets.UTF_8
                );

                CSVPrinter printer = new CSVPrinter(
                        writer,
                        CSVFormat.DEFAULT.builder()
                                .setHeader(
                                        "ROW_NUMBER",
                                        "PLAN_NO",
                                        "STATUS",
                                        "REASON"
                                )
                                .build()
                )
        ) {

            for (ClientDataRowReport report : reports) {

                printer.printRecord(
                        report.rowNumber(),
                        report.planNumber(),
                        report.status(),
                        report.reason()
                );
            }
        }
    }
}
