package com.time.docaccess.repository;

import com.time.docaccess.model.SecureDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SecureDocumentRepository extends MongoRepository<SecureDocument, String> {
}
