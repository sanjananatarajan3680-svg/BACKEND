package com.time.docaccess.repository;

import com.time.docaccess.model.AccessRequest;
import com.time.docaccess.model.RequestStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface AccessRequestRepository extends MongoRepository<AccessRequest, String> {
    Optional<AccessRequest> findByUserIdAndDocumentId(String userId, String documentId);
    List<AccessRequest> findByUserIdOrderByRequestedAtDesc(String userId);
    List<AccessRequest> findByStatusOrderByRequestedAtDesc(RequestStatus status);
    List<AccessRequest> findAllByOrderByRequestedAtDesc();
    void deleteByDocumentId(String documentId);
}
