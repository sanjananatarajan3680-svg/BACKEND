package com.time.docaccess.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/** Collection: documents (metadata only; file bytes live in document_files) */
@Document(collection = "documents")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SecureDocument {
    @Id
    private String id;
    private String title;
    private String description;
    private String category;
    private String fileName;
    private String contentType;
    private long fileSize;
    private String uploadedById;
    private String uploadedByName;
    private Instant uploadedAt;
}
