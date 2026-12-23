
package com.example.repair;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/claims")
public class ClaimCalculationController {

    private final JdbcTemplate jdbc;
    private final ClaimPayableCalculator calculator;

    public ClaimCalculationController(
            JdbcTemplate jdbc,
            ClaimPayableCalculator calculator) {
        this.jdbc = jdbc;
        this.calculator = calculator;
    }

    @PostMapping("/{claimId}/calculation")
    public CalculationResponse calculate(
            @PathVariable Long claimId,
            @RequestBody CalculationRequest request,
            Authentication authentication) {

        Integer count = jdbc.queryForObject("""
            SELECT COUNT(*)
            FROM service_claim c
            JOIN app_user u
              ON c.company_id = u.company_id
             AND c.registered_by = u.user_id
            WHERE c.claim_id = ?
              AND LOWER(u.email) = LOWER(?)
            """,
                Integer.class,
                claimId,
                authentication.getName());

        if (count == null || count == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Claim not found");
        }

        if (request.lines() == null || request.lines().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one estimate line is required");
        }

        try {
            var result = calculator.calculateRepair(
                    request.lines(),
                    request.invoiceAmount(),
                    request.alreadyPaid(),
                    RoundingMode.HALF_UP
            );

            return new CalculationResponse(
                    claimId,
                    result.lines(),
                    result.totalPayable()
            );

        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    exception.getMessage()
            );
        }
    }

    public record CalculationRequest(
            BigDecimal invoiceAmount,
            BigDecimal alreadyPaid,
            List<ClaimPayableCalculator.EstimateLine> lines
    ) {}

    public record CalculationResponse(
            Long claimId,
            List<ClaimPayableCalculator.LinePayable> lines,
            BigDecimal totalPayable
    ) {}
}
