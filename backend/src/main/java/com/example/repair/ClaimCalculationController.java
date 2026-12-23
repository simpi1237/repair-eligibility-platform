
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

    private void checkClaimAccess(
            Long claimId,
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
    }

    // Existing repair calculation API
    @PostMapping("/{claimId}/calculation")
    public CalculationResponse calculate(
            @PathVariable Long claimId,
            @RequestBody CalculationRequest request,
            Authentication authentication) {

        checkClaimAccess(claimId, authentication);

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

            BigDecimal depreciatedValue = null;
            BigDecimal berThreshold = null;
            Boolean beyondEconomicalRepair = null;

            if (request.applianceAgeMonths() != null) {

                depreciatedValue =
                        calculator.calculateDepreciatedValue(
                                request.invoiceAmount(),
                                request.applianceAgeMonths()
                        );

                berThreshold =
                        calculator.calculateBerThreshold(
                                depreciatedValue
                        );

                BigDecimal repairEstimate = request.lines()
                        .stream()
                        .map(ClaimPayableCalculator.EstimateLine::estimatedAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                beyondEconomicalRepair =
                        calculator.isBeyondEconomicalRepair(
                                repairEstimate,
                                depreciatedValue
                        );
            }

            return new CalculationResponse(
                    claimId,
                    result.lines(),
                    result.totalPayable(),
                    depreciatedValue,
                    berThreshold,
                    beyondEconomicalRepair
            );

        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    exception.getMessage()
            );
        }
    }

    // New replacement voucher API
    @PostMapping("/{claimId}/replacement-voucher")
    public ReplacementVoucherResponse calculateReplacementVoucher(
            @PathVariable Long claimId,
            @RequestBody ReplacementVoucherRequest request,
            Authentication authentication) {

        checkClaimAccess(claimId, authentication);

        if (request.applianceAgeMonths() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Appliance age is required");
        }

        try {
            BigDecimal depreciatedValue =
                    calculator.calculateDepreciatedValue(
                            request.invoiceAmount(),
                            request.applianceAgeMonths()
                    );

            BigDecimal voucher =
                    calculator.calculateReplacementVoucher(
                            depreciatedValue,
                            request.alreadyPaid(),
                            RoundingMode.HALF_UP
                    );

            return new ReplacementVoucherResponse(
                    claimId,
                    depreciatedValue,
                    request.alreadyPaid(),
                    voucher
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
            List<ClaimPayableCalculator.EstimateLine> lines,
            Integer applianceAgeMonths
    ) {}

    public record CalculationResponse(
            Long claimId,
            List<ClaimPayableCalculator.LinePayable> lines,
            BigDecimal totalPayable,
            BigDecimal depreciatedValue,
            BigDecimal berThreshold,
            Boolean beyondEconomicalRepair
    ) {}

    public record ReplacementVoucherRequest(
            BigDecimal invoiceAmount,
            BigDecimal alreadyPaid,
            Integer applianceAgeMonths
    ) {}

    public record ReplacementVoucherResponse(
            Long claimId,
            BigDecimal depreciatedValue,
            BigDecimal alreadyPaid,
            BigDecimal replacementVoucher
    ) {}
}
