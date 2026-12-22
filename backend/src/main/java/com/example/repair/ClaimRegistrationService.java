
package com.example.repair;

import java.time.LocalDate;
import java.time.Year;
import java.time.Month;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ClaimRegistrationService {

    private final JdbcTemplate jdbc;
    private final CoverValidationService coverValidationService;

    public ClaimRegistrationService(
            JdbcTemplate jdbc,
            CoverValidationService coverValidationService) {
        this.jdbc = jdbc;
        this.coverValidationService = coverValidationService;
    }

    @Transactional
    public Long registerClaim(
            String email,
            Long branchId,
            Long planId,
            LocalDate dateOfFault) {

        Map<String, Object> user = jdbc.queryForMap("""
            SELECT user_id, company_id
            FROM app_user
            WHERE LOWER(email) = LOWER(?)
              AND is_active = TRUE
            """, email);

        Long userId = (Long) user.get("user_id");
        Long companyId = (Long) user.get("company_id");

        Integer branchAccess = jdbc.queryForObject("""
            SELECT COUNT(*)
            FROM user_branch
            WHERE company_id = ?
              AND user_id = ?
              AND branch_id = ?
            """, Integer.class, companyId, userId, branchId);

        if (branchAccess == null || branchAccess == 0) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "User does not have access to this branch");
        }

        Map<String, Object> plan = jdbc.queryForMap("""
            SELECT cover_start_date, cover_end_date
            FROM service_plan
            WHERE company_id = ?
              AND plan_id = ?
              AND is_active = TRUE
            """, companyId, planId);

        LocalDate startDate =
                ((java.sql.Date) plan.get("cover_start_date")).toLocalDate();

        LocalDate endDate =
                ((java.sql.Date) plan.get("cover_end_date")).toLocalDate();

        coverValidationService.validateCover(
                startDate, endDate, dateOfFault);

        int currentYear = dateOfFault.getYear();
        int financialYearStart = dateOfFault.getMonthValue() >= 4
                ? currentYear : currentYear - 1;

        String financialYear = financialYearStart + "-"
                + (financialYearStart + 1);

        jdbc.update("""
            INSERT INTO claim_sequence_counter
                (company_id, branch_id, financial_year, last_sequence)
            VALUES (?, ?, ?, 0)
            ON CONFLICT (company_id, branch_id, financial_year)
            DO NOTHING
            """, companyId, branchId, financialYear);

        Long sequence = jdbc.queryForObject("""
            UPDATE claim_sequence_counter
            SET last_sequence = last_sequence + 1
            WHERE company_id = ?
              AND branch_id = ?
              AND financial_year = ?
            RETURNING last_sequence
            """, Long.class, companyId, branchId, financialYear);

        String branchCode = jdbc.queryForObject("""
            SELECT branch_code
            FROM branch
            WHERE company_id = ?
              AND branch_id = ?
            """, String.class, companyId, branchId);

        String claimNumber = String.format(
                "%s/%s/%06d",
                branchCode,
                financialYear,
                sequence);

        return jdbc.queryForObject("""
            INSERT INTO service_claim
                (company_id, branch_id, registered_by,
                 claim_number, financial_year, sequence_number,
                 plan_id, date_of_fault)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            RETURNING claim_id
            """,
                Long.class,
                companyId,
                branchId,
                userId,
                claimNumber,
                financialYear,
                sequence,
                planId,
                java.sql.Date.valueOf(dateOfFault));
    }
}
