package com.time.docaccess.dto;

import com.time.docaccess.model.RequestStatus;

import java.time.Instant;

public record AccessRequestResponse(
        String id,
        String documentId,
        String documentTitle,
        String userId,
        String userName,
        String userEmail,
        RequestStatus status,
        Instant requestedAt,
        Instant decidedAt,
        String decidedBy) {
}
