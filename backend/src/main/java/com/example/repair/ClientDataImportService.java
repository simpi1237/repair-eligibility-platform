package com.example.repair;

import java.nio.file.Path;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClientDataImportService {

    private final ClientDataLoader loader;
    private final JdbcTemplate jdbc;

    public ClientDataImportService(
            ClientDataLoader loader,
            JdbcTemplate jdbc) {
        this.loader = loader;
        this.jdbc = jdbc;
    }

    @Transactional
    public int importFile(
            long companyId,
            Path filePath,
            String sourceFile) throws Exception {

        List<ClientDataLoader.ClientDataRow> rows =
                loader.readRows(filePath);

        List<ClientDataRowReport> reports =
                loader.classifyRows(rows);

        int inserted = 0;

        for (int i = 0; i < rows.size(); i++) {

            ClientDataLoader.ClientDataRow row = rows.get(i);
            ClientDataRowReport report = reports.get(i);

            String json = new com.fasterxml.jackson.databind.ObjectMapper()
                    .writeValueAsString(row.values());

            inserted += jdbc.update("""
                INSERT INTO client_data_import_row
                    (company_id, source_file, source_row_number,
                     plan_number, row_status, report_reason, original_data)
                VALUES (?, ?, ?, ?, ?, ?, CAST(? AS JSONB))
                ON CONFLICT (company_id, source_file, source_row_number)
                DO NOTHING
                """,
                    companyId,
                    sourceFile,
                    row.rowNumber(),
                    report.planNumber(),
                    report.status().name(),
                    report.reason(),
                    json
            );
        }

        return inserted;
    }

    public long countImportedRows(long companyId, String sourceFile) {
        return jdbc.queryForObject("""
            SELECT COUNT(*)
            FROM client_data_import_row
            WHERE company_id = ?
              AND source_file = ?
            """,
                Long.class,
                companyId,
                sourceFile
        );
    }
}