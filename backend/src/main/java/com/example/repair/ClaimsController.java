
package com.example.repair;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/claims")
public class ClaimsController {

    private final JdbcTemplate jdbcTemplate;

    public ClaimsController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public List<ClaimResponse> getClaims(Authentication authentication) {

        String sql = """
            SELECT c.claim_id,
                   c.claim_number,
                   c.financial_year,
                   c.current_stage,
                   c.created_at
            FROM service_claim c
            JOIN app_user u
              ON c.company_id = u.company_id
            WHERE LOWER(u.email) = LOWER(?)
            ORDER BY c.created_at DESC
            """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new ClaimResponse(
                        rs.getLong("claim_id"),
                        rs.getString("claim_number"),
                        rs.getString("financial_year"),
                        rs.getString("current_stage"),
                        rs.getTimestamp("created_at").toInstant().toString()
                ),
                authentication.getName()
        );
    }

    public record ClaimResponse(
            Long claimId,
            String claimNumber,
            String financialYear,
            String currentStage,
            String createdAt
    ) {}
}

