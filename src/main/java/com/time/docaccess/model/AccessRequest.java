package com.time.docaccess.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/** Collection: access_requests (one row per user + document pair) */
@Document(collection = "access_requests")
@CompoundIndex(name = "user_document_unique", def = "{'userId': 1, 'documentId': 1}", unique = true)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AccessRequest {
    @Id
    private String id;
    private String userId;
    private String userName;
    private String userEmail;
    private String documentId;
    private RequestStatus status;
    private Instant requestedAt;
    private Instant decidedAt;
    private String decidedBy;
}
