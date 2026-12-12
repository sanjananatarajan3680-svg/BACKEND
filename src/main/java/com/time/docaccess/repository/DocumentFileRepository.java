package com.time.docaccess.repository;

import com.time.docaccess.model.DocumentFile;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DocumentFileRepository extends MongoRepository<DocumentFile, String> {
}
