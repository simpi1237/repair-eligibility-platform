
package com.example.repair;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class ClaimRegistrationConcurrencyTest {

    @Autowired
    private ClaimRegistrationService registrationService;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void shouldGenerate20ConsecutiveClaimNumbersInParallel()
            throws Exception {

        String email = "admin@demo.com";
        String branchCode = "BR001";
        LocalDate dateOfFault = LocalDate.now();

        Long companyId = jdbc.queryForObject("""
                SELECT company_id
                FROM organisation
                WHERE organisation_code = 'DEMO'
                """, Long.class);

        Long branchId = jdbc.queryForObject("""
                SELECT branch_id
                FROM branch
                WHERE company_id = ?
                  AND branch_code = ?
                """, Long.class, companyId, branchCode);

        Long planId = jdbc.queryForObject("""
                SELECT plan_id
                FROM service_plan
                WHERE company_id = ?
                  AND plan_number = 'PLAN-EW-001'
                """, Long.class, companyId);

        int yearStart = dateOfFault.getMonthValue() >= 4
                ? dateOfFault.getYear()
                : dateOfFault.getYear() - 1;

        String financialYear =
                yearStart + "-" + (yearStart + 1);

        Long previousSequence = jdbc.queryForObject("""
                SELECT COALESCE(
                    (
                        SELECT last_sequence
                        FROM claim_sequence_counter
                        WHERE company_id = ?
                          AND branch_id = ?
                          AND financial_year = ?
                    ),
                    0
                )
                """, Long.class,
                companyId, branchId, financialYear);

        int threadCount = 20;

        ExecutorService executor =
                Executors.newFixedThreadPool(threadCount);

        CountDownLatch startSignal = new CountDownLatch(1);

        List<Future<Long>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < threadCount; i++) {

                futures.add(executor.submit(() -> {

                    startSignal.await();

                    return registrationService.registerClaim(
                            email,
                            branchId,
                            planId,
                            dateOfFault
                    );
                }));
            }

            startSignal.countDown();

            List<Long> claimIds = new ArrayList<>();

            for (Future<Long> future : futures) {
                claimIds.add(future.get(60, TimeUnit.SECONDS));
            }

            assertEquals(20, claimIds.size());

            List<Long> sequences = new ArrayList<>();
            List<String> claimNumbers = new ArrayList<>();

            for (Long claimId : claimIds) {

                var claim = jdbc.queryForMap("""
                        SELECT claim_number, sequence_number
                        FROM service_claim
                        WHERE claim_id = ?
                        """, claimId);

                claimNumbers.add(
                        (String) claim.get("claim_number"));

                sequences.add(
                        ((Number) claim.get("sequence_number"))
                                .longValue());
            }

            assertEquals(
                    20,
                    claimNumbers.stream().distinct().count(),
                    "Claim numbers must be unique");

            assertEquals(
                    20,
                    sequences.stream().distinct().count(),
                    "Sequence values must be unique");

            Collections.sort(sequences);

            for (int i = 0; i < 20; i++) {

                assertEquals(
                        previousSequence + i + 1,
                        sequences.get(i),
                        "Sequence must be consecutive without gaps");
            }

            for (String claimNumber : claimNumbers) {

                assertTrue(claimNumber.startsWith(
                        branchCode + "/" + financialYear + "/"));
            }

            System.out.println(
                    "Parallel claim registrations: 20");

            System.out.println(
                    "Unique claim numbers: 20");

            System.out.println(
                    "Consecutive sequence: PASS");

            System.out.println(
                    "Financial year: " + financialYear);

        } finally {

            executor.shutdownNow();
        }
    }
}
