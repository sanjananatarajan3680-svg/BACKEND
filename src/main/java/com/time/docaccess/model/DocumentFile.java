package com.time.docaccess.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Collection: document_files
 * The _id equals the id of the matching documents entry. Storing bytes in MongoDB keeps
 * everything persistent even on hosts with an ephemeral disk (Render, Railway, ...).
 */
@Document(collection = "document_files")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class DocumentFile {
    @Id
    private String id;
    private byte[] data;
}
