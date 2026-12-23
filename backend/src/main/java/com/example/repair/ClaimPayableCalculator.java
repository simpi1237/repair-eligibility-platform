
package com.example.repair;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class ClaimPayableCalculator {

    public record EstimateLine(
            String description,
            BigDecimal estimatedAmount,
            BigDecimal approvedAmount
    ) {}

    public record LinePayable(
            String description,
            BigDecimal payableAmount
    ) {}

    public record RepairCalculation(
            List<LinePayable> lines,
            BigDecimal totalPayable
    ) {}

    public RepairCalculation calculateRepair(
            List<EstimateLine> estimateLines,
            BigDecimal invoiceAmount,
            BigDecimal alreadyPaid,
            RoundingMode roundingMode) {

        validateMoney(invoiceAmount, "Invoice amount");
        validateMoney(alreadyPaid, "Already paid amount");

        List<LinePayable> payableLines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (EstimateLine line : estimateLines) {

            validateMoney(line.estimatedAmount(), "Estimated amount");
            validateMoney(line.approvedAmount(), "Approved amount");

            if (line.approvedAmount().compareTo(
                    line.estimatedAmount()) > 0) {
                throw new IllegalArgumentException(
                        "Approved amount cannot exceed estimated amount");
            }

            payableLines.add(new LinePayable(
                    line.description(),
                    line.approvedAmount()
            ));

            total = total.add(line.approvedAmount());
        }

        BigDecimal remainingLimit = invoiceAmount.subtract(alreadyPaid);

        if (total.compareTo(remainingLimit) > 0) {
            throw new IllegalArgumentException(
                    "Total payable exceeds remaining invoice limit");
        }

        BigDecimal roundedTotal = total.setScale(0, roundingMode);

        return new RepairCalculation(
                List.copyOf(payableLines),
                roundedTotal
        );
    }
    public BigDecimal calculateDepreciatedValue(
            BigDecimal invoiceAmount,
            int applianceAgeMonths) {

        validateMoney(invoiceAmount, "Invoice amount");

        if (applianceAgeMonths < 0) {
            throw new IllegalArgumentException(
                    "Appliance age cannot be negative");
        }

        BigDecimal depreciationPercentage;

        if (applianceAgeMonths <= 12) {
            depreciationPercentage = new BigDecimal("100");
        } else if (applianceAgeMonths <= 24) {
            depreciationPercentage = new BigDecimal("80");
        } else if (applianceAgeMonths <= 36) {
            depreciationPercentage = new BigDecimal("65");
        } else if (applianceAgeMonths <= 48) {
            depreciationPercentage = new BigDecimal("50");
        } else {
            depreciationPercentage = new BigDecimal("40");
        }

        return invoiceAmount
                .multiply(depreciationPercentage)
                .divide(new BigDecimal("100"));
    }

    public BigDecimal calculateBerThreshold(
            BigDecimal depreciatedValue) {

        validateMoney(depreciatedValue, "Depreciated value");

        return depreciatedValue
                .multiply(new BigDecimal("0.70"));
    }

    public boolean isBeyondEconomicalRepair(
            BigDecimal repairEstimate,
            BigDecimal depreciatedValue) {

        validateMoney(repairEstimate, "Repair estimate");
        validateMoney(depreciatedValue, "Depreciated value");

        BigDecimal berThreshold =
                calculateBerThreshold(depreciatedValue);

        return repairEstimate.compareTo(berThreshold) > 0;
    }

    public BigDecimal calculateReplacementVoucher(
            BigDecimal depreciatedValue,
            BigDecimal alreadyPaid,
            RoundingMode roundingMode) {

        validateMoney(depreciatedValue, "Depreciated value");
        validateMoney(alreadyPaid, "Already paid amount");

        BigDecimal voucher = depreciatedValue.subtract(alreadyPaid);

        if (voucher.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Already paid amount exceeds depreciated value");
        }

        return voucher.setScale(0, roundingMode);
    }

    private void validateMoney(BigDecimal amount, String fieldName) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be zero or greater");
        }
    }
}
