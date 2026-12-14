
package com.example.repair;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

@Service
public class CoverValidationService {

    public boolean isCoverInForce(
            LocalDate coverStartDate,
            LocalDate coverEndDate,
            LocalDate dateOfFault) {

        if (coverStartDate == null ||
                coverEndDate == null ||
                dateOfFault == null) {
            throw new IllegalArgumentException(
                    "Cover dates and date of fault are required");
        }

        if (coverEndDate.isBefore(coverStartDate)) {
            throw new IllegalArgumentException(
                    "Cover end date cannot be before start date");
        }

        return !dateOfFault.isBefore(coverStartDate)
                && !dateOfFault.isAfter(coverEndDate);
    }

    public void validateCover(
            LocalDate coverStartDate,
            LocalDate coverEndDate,
            LocalDate dateOfFault) {

        if (!isCoverInForce(
                coverStartDate, coverEndDate, dateOfFault)) {
            throw new IllegalArgumentException(
                    "Claim registration refused: plan cover was not in force on date of fault");
        }
    }
}
