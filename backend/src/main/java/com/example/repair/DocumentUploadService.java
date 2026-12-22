
package com.example.repair;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

import org.apache.tika.Tika;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DocumentUploadService {

    private static final long MAX_FILE_SIZE = 8 * 1024 * 1024;

    private final JdbcTemplate jdbc;
    private final Tika tika = new Tika();

    public DocumentUploadService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public Long uploadDocument(
            String email,
            Long claimId,
            String documentType,
            MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "File is empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "File size must not exceed 8 MB");
        }

        if (!isAllowedDocumentType(documentType)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid document type");
        }

        String contentType;

        try {
            contentType = tika.detect(file.getInputStream());
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to detect file type");
        }

        if (!isAllowedContentType(contentType)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only JPG, PNG, WEBP and PDF files are allowed");
        }

        Map<String, Object> user = jdbc.queryForMap("""
            SELECT user_id, company_id
            FROM app_user
            WHERE LOWER(email) = LOWER(?)
              AND is_active = TRUE
            """, email);

        Long userId = ((Number) user.get("user_id")).longValue();
        Long companyId = ((Number) user.get("company_id")).longValue();

        Integer claimAccess = jdbc.queryForObject("""
            SELECT COUNT(*)
            FROM service_claim c
            JOIN user_branch ub
              ON ub.company_id = c.company_id
             AND ub.branch_id = c.branch_id
            WHERE c.company_id = ?
              AND c.claim_id = ?
              AND ub.user_id = ?
            """, Integer.class, companyId, claimId, userId);

        if (claimAccess == null || claimAccess == 0) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not have access to this claim");
        }

        byte[] fileData;

        try {
            fileData = file.getBytes();
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to read uploaded file");
        }

        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null || originalFilename.isBlank()) {
            originalFilename = "upload";
        }

        originalFilename = originalFilename.replaceAll("[\\\\/]", "_");

        if (originalFilename.length() > 255) {
            originalFilename = originalFilename.substring(0, 255);
        }

        return jdbc.queryForObject("""
            INSERT INTO claim_document
                (company_id, claim_id, uploaded_by,
                 document_type, original_filename,
                 content_type, file_size, file_data)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            RETURNING document_id
            """,
                Long.class,
                companyId,
                claimId,
                userId,
                documentType,
                originalFilename,
                contentType,
                fileData.length,
                fileData);
    }

    private boolean isAllowedDocumentType(String documentType) {
        return documentType != null &&
                switch (documentType) {
                    case "INVOICE", "SERIAL_PLATE",
                         "FAULT_PHOTO", "SUPPORTING_DOC" -> true;
                    default -> false;
                };
    }

    private boolean isAllowedContentType(String contentType) {
        return contentType != null &&
                switch (contentType) {
                    case "image/jpeg",
                         "image/png",
                         "image/webp",
                         "application/pdf" -> true;
                    default -> false;
                };
    }
}
