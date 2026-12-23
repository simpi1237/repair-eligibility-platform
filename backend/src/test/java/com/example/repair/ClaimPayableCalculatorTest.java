
package com.example.repair;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.junit.jupiter.api.Test;

class ClaimPayableCalculatorTest {

    private final ClaimPayableCalculator calculator =
            new ClaimPayableCalculator();

    @Test
    void shouldCalculateServiceJobSheetPayable() {

        var result = calculator.calculateRepair(
                List.of(
                        new ClaimPayableCalculator.EstimateLine(
                                "Compressor",
                                new BigDecimal("6800"),
                                new BigDecimal("6800")
                        ),
                        new ClaimPayableCalculator.EstimateLine(
                                "Gas charging",
                                new BigDecimal("1200"),
                                new BigDecimal("900")
                        ),
                        new ClaimPayableCalculator.EstimateLine(
                                "Visit charge",
                                new BigDecimal("350"),
                                new BigDecimal("350")
                        )
                ),
                new BigDecimal("32990"),
                BigDecimal.ZERO,
                RoundingMode.HALF_UP
        );

        assertEquals(
                new BigDecimal("8050"),
                result.totalPayable()
        );

        assertEquals(3, result.lines().size());
    }

    @Test
    void shouldCalculateReplacementVoucher() {

        BigDecimal result =
                calculator.calculateReplacementVoucher(
                        new BigDecimal("21443.50"),
                        new BigDecimal("2350"),
                        RoundingMode.HALF_UP
                );

        assertEquals(
                new BigDecimal("19094"),
                result
        );
    }

    @Test
    void shouldCalculateInternalRepairTestCase() {

        var result = calculator.calculateRepair(
                List.of(
                        new ClaimPayableCalculator.EstimateLine(
                                "Parts",
                                new BigDecimal("8000"),
                                new BigDecimal("8000")
                        ),
                        new ClaimPayableCalculator.EstimateLine(
                                "Labour",
                                new BigDecimal("2500"),
                                new BigDecimal("2500")
                        )
                ),
                new BigDecimal("20000"),
                new BigDecimal("6000"),
                RoundingMode.HALF_UP
        );

        assertEquals(
                new BigDecimal("10500"),
                result.totalPayable()
        );
    }
}
