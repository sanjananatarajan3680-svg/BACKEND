package com.time.docaccess.dto;

import java.time.Instant;

/**
 * accessStatus: NOT_REQUESTED | PENDING | APPROVED | REJECTED for USER, "ADMIN" for admins.
 * downloadable: true only when the caller is allowed to download right now.
 */
public record DocumentResponse(
        String id,
        String title,
        String description,
        String category,
        String fileName,
        String contentType,
        long fileSize,
        String uploadedBy,
        Instant uploadedAt,
        String accessStatus,
        boolean downloadable) {
}
