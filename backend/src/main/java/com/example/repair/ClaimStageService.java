
package com.example.repair;

import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ClaimStageService {

    private final JdbcTemplate jdbc;
    private final RequiredDocumentsService requiredDocumentsService;

    private static final Set<String> ALLOWED_STAGES = Set.of(
            "REGISTERED",
            "UNDER_REVIEW",
            "APPROVED",
            "REPAIR_IN_PROGRESS",
            "COMPLETED",
            "REJECTED"
    );

    public ClaimStageService(
            JdbcTemplate jdbc,
            RequiredDocumentsService requiredDocumentsService) {
        this.jdbc = jdbc;
        this.requiredDocumentsService = requiredDocumentsService;
    }

    @Transactional
    public void moveToNextStage(
            String email,
            Long claimId,
            String nextStage) {

        if (nextStage == null ||
                !ALLOWED_STAGES.contains(nextStage)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid claim stage");
        }

        Map<String, Object> claim = jdbc.queryForMap("""
            SELECT c.current_stage
            FROM service_claim c
            JOIN app_user u
              ON c.company_id = u.company_id
            JOIN user_branch ub
              ON ub.company_id = c.company_id
             AND ub.branch_id = c.branch_id
             AND ub.user_id = u.user_id
            WHERE c.claim_id = ?
              AND LOWER(u.email) = LOWER(?)
              AND u.is_active = TRUE
            """, claimId, email);

        String currentStage =
                (String) claim.get("current_stage");

        if ("REGISTERED".equals(currentStage)) {

            requiredDocumentsService
                    .validateRequiredDocuments(claimId);

            if (!"UNDER_REVIEW".equals(nextStage)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Registered claims can only move to UNDER_REVIEW");
            }

        } else {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Stage transition is not allowed");
        }

        jdbc.update("""
            UPDATE service_claim
            SET current_stage = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE claim_id = ?
            """, nextStage, claimId);
    }
}
