package com.example.repair;

import java.nio.file.Path;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
public class ClientDataImportRunner implements CommandLineRunner {

    private final ClientDataImportService importService;
    private final JdbcTemplate jdbc;

    public ClientDataImportRunner(
            ClientDataImportService importService,
            JdbcTemplate jdbc) {
        this.importService = importService;
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) throws Exception {

        Long companyId = jdbc.queryForObject(
                "SELECT company_id FROM organisation WHERE organisation_code = ?",
                Long.class,
                "DEMO"
        );

        Path file = Path.of(
                "/app/data/SAS_PLANS_19NOV.csv"
        );

        String sourceFile = "SAS_PLANS_19NOV.csv";

        int inserted = importService.importFile(
                companyId,
                file,
                sourceFile
        );

        long total = importService.countImportedRows(
                companyId,
                sourceFile
        );

        System.out.println("Client CSV import finished.");
        System.out.println("New rows inserted: " + inserted);
        System.out.println("Total rows stored: " + total);
    }
}