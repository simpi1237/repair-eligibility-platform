
package com.example.repair;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class RequiredDocumentsService {

    private final JdbcTemplate jdbc;

    public RequiredDocumentsService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void validateRequiredDocuments(Long claimId) {

        List<Map<String, Object>> claims = jdbc.query("""
            SELECT sc.company_id, sp.plan_type
            FROM service_claim sc
            JOIN service_plan sp
              ON sc.company_id = sp.company_id
             AND sc.plan_id = sp.plan_id
            WHERE sc.claim_id = ?
            """,
                (rs, rowNum) -> Map.of(
                        "company_id", rs.getLong("company_id"),
                        "plan_type", rs.getString("plan_type") == null
                                ? ""
                                : rs.getString("plan_type")
                ),
                claimId
        );

        if (claims.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Claim or service plan not found"
            );
        }

        Long companyId = (Long) claims.get(0).get("company_id");
        String planType = (String) claims.get(0).get("plan_type");

        List<String> requiredDocuments = switch (planType) {
            case "EW", "ADLD", "COMBO" ->
                    List.of("INVOICE", "SERIAL_PLATE", "FAULT_PHOTO");

            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid or missing claim plan type"
            );
        };

        List<String> uploadedDocuments = jdbc.queryForList("""
            SELECT DISTINCT document_type
            FROM claim_document
            WHERE company_id = ?
              AND claim_id = ?
            """,
                String.class,
                companyId,
                claimId
        );

        List<String> missingDocuments = requiredDocuments.stream()
                .filter(doc -> !uploadedDocuments.contains(doc))
                .toList();

        if (!missingDocuments.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Missing required documents: " + missingDocuments
            );
        }
    }
}
