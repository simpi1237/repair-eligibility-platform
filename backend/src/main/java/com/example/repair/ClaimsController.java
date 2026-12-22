
package com.example.repair;

import java.time.LocalDate;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/claims")
public class ClaimsController {

    private final JdbcTemplate jdbcTemplate;
    private final ClaimRegistrationService claimRegistrationService;
    private final DocumentUploadService documentUploadService;
    private final ClaimStageService claimStageService;

    public ClaimsController(
            JdbcTemplate jdbcTemplate,
            ClaimRegistrationService claimRegistrationService,
            DocumentUploadService documentUploadService,
            ClaimStageService claimStageService) {

        this.jdbcTemplate = jdbcTemplate;
        this.claimRegistrationService = claimRegistrationService;
        this.documentUploadService = documentUploadService;
        this.claimStageService = claimStageService;
    }

    @GetMapping
    public List<ClaimResponse> getClaims(
            Authentication authentication) {

        String sql = """
            SELECT c.claim_id,
                   c.claim_number,
                   c.financial_year,
                   c.current_stage,
                   c.created_at
            FROM service_claim c
            JOIN app_user u
              ON c.company_id = u.company_id
             AND c.registered_by = u.user_id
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
                        rs.getTimestamp("created_at")
                                .toInstant().toString()
                ),
                authentication.getName()
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimRegistrationResponse registerClaim(
            @RequestBody ClaimRegistrationRequest request,
            Authentication authentication) {

        Long claimId = claimRegistrationService.registerClaim(
                authentication.getName(),
                request.branchId(),
                request.planId(),
                request.dateOfFault()
        );

        return new ClaimRegistrationResponse(
                claimId,
                "Claim registered successfully"
        );
    }

    @PostMapping(
            value = "/{claimId}/documents",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentUploadResponse uploadDocument(
            @PathVariable Long claimId,
            @RequestParam("documentType") String documentType,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        Long documentId = documentUploadService.uploadDocument(
                authentication.getName(),
                claimId,
                documentType,
                file
        );

        return new DocumentUploadResponse(
                documentId,
                "Document uploaded successfully"
        );
    }

    @PostMapping("/{claimId}/stage")
    public StageUpdateResponse moveClaimToNextStage(
            @PathVariable Long claimId,
            @RequestParam String nextStage,
            Authentication authentication) {

        claimStageService.moveToNextStage(
                authentication.getName(),
                claimId,
                nextStage
        );

        return new StageUpdateResponse(
                claimId,
                nextStage,
                "Claim stage updated successfully"
        );
    }

    public record ClaimRegistrationRequest(
            Long branchId,
            Long planId,
            LocalDate dateOfFault
    ) {}

    public record ClaimRegistrationResponse(
            Long claimId,
            String message
    ) {}

    public record DocumentUploadResponse(
            Long documentId,
            String message
    ) {}

    public record StageUpdateResponse(
            Long claimId,
            String currentStage,
            String message
    ) {}

    public record ClaimResponse(
            Long claimId,
            String claimNumber,
            String financialYear,
            String currentStage,
            String createdAt
    ) {}
}
