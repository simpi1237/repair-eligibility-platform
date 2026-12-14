
package com.example.repair;

import static org.junit.jupiter.api .Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class CoverValidationServiceTest {

    private final CoverValidationService service =
            new CoverValidationService();

    @Test
    void shouldRegisterClaimWhenCoverIsActiveOnDateOfFault() {

        LocalDate coverStartDate = LocalDate.of(2026, 1, 1);
        LocalDate coverEndDate = LocalDate.of(2026, 12, 31);
        LocalDate dateOfFault = LocalDate.of(2026, 6, 15);

        assertDoesNotThrow(() ->
                service.validateCover(
                        coverStartDate,
                        coverEndDate,
                        dateOfFault
                )
        );
    }

    @Test
    void shouldRejectClaimWhenCoverIsNotActiveOnDateOfFault() {

        LocalDate coverStartDate = LocalDate.of(2026, 1, 1);
        LocalDate coverEndDate = LocalDate.of(2026, 12, 31);
        LocalDate dateOfFault = LocalDate.of(2027, 1, 15);

        assertThrows(IllegalArgumentException.class, () ->
                service.validateCover(
                        coverStartDate,
                        coverEndDate,
                        dateOfFault
                )
        );
    }
}
