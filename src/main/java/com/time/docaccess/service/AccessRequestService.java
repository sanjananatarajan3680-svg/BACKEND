package com.time.docaccess.service;

import com.time.docaccess.dto.AccessRequestResponse;
import com.time.docaccess.model.AccessRequest;
import com.time.docaccess.model.RequestStatus;
import com.time.docaccess.model.SecureDocument;
import com.time.docaccess.repository.AccessRequestRepository;
import com.time.docaccess.repository.SecureDocumentRepository;
import com.time.docaccess.security.AuthUser;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AccessRequestService {

    private final AccessRequestRepository accessRequestRepository;
    private final SecureDocumentRepository documentRepository;

    public AccessRequestService(AccessRequestRepository accessRequestRepository,
                                SecureDocumentRepository documentRepository) {
        this.accessRequestRepository = accessRequestRepository;
        this.documentRepository = documentRepository;
    }

    /** USER asks for access. PENDING/APPROVED -> 409. A REJECTED request can be re-submitted. */
    public AccessRequestResponse requestAccess(String documentId, AuthUser user) {
        SecureDocument doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found"));

        AccessRequest request = accessRequestRepository.findByUserIdAndDocumentId(user.id(), documentId)
                .orElse(null);

        if (request != null) {
            if (request.getStatus() == RequestStatus.PENDING) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Access request is already pending");
            }
            if (request.getStatus() == RequestStatus.APPROVED) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Access is already approved");
            }
            request.setStatus(RequestStatus.PENDING);      // re-request after a rejection
            request.setRequestedAt(Instant.now());
            request.setDecidedAt(null);
            request.setDecidedBy(null);
        } else {
            request = AccessRequest.builder()
                    .userId(user.id())
                    .userName(user.name())
                    .userEmail(user.email())
                    .documentId(documentId)
                    .status(RequestStatus.PENDING)
                    .requestedAt(Instant.now())
                    .build();
        }

        try {
            request = accessRequestRepository.save(request);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Access request already exists");
        }
        return toResponse(request, Map.of(doc.getId(), doc));
    }

    public List<AccessRequestResponse> myRequests(AuthUser user) {
        return toResponses(accessRequestRepository.findByUserIdOrderByRequestedAtDesc(user.id()));
    }

    /** ADMIN: all requests, optionally filtered by status. */
    public List<AccessRequestResponse> listAll(RequestStatus status) {
        List<AccessRequest> requests = (status == null)
                ? accessRequestRepository.findAllByOrderByRequestedAtDesc()
                : accessRequestRepository.findByStatusOrderByRequestedAtDesc(status);
        return toResponses(requests);
    }

    /** ADMIN decides on a PENDING request. */
    public AccessRequestResponse decide(String requestId, boolean approve, AuthUser admin) {
        AccessRequest request = accessRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Access request not found"));
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Request has already been " + request.getStatus().name().toLowerCase());
        }
        request.setStatus(approve ? RequestStatus.APPROVED : RequestStatus.REJECTED);
        request.setDecidedAt(Instant.now());
        request.setDecidedBy(admin.name());
        return toResponses(List.of(accessRequestRepository.save(request))).get(0);
    }

    // ---------------- helpers ----------------

    private List<AccessRequestResponse> toResponses(List<AccessRequest> requests) {
        Set<String> docIds = requests.stream().map(AccessRequest::getDocumentId).collect(Collectors.toSet());
        Map<String, SecureDocument> docs = documentRepository.findAllById(docIds).stream()
                .collect(Collectors.toMap(SecureDocument::getId, d -> d));
        return requests.stream().map(r -> toResponse(r, docs)).toList();
    }

    private AccessRequestResponse toResponse(AccessRequest r, Map<String, SecureDocument> docs) {
        SecureDocument d = docs.get(r.getDocumentId());
        return new AccessRequestResponse(r.getId(), r.getDocumentId(),
                d == null ? "(deleted document)" : d.getTitle(),
                r.getUserId(), r.getUserName(), r.getUserEmail(),
                r.getStatus(), r.getRequestedAt(), r.getDecidedAt(), r.getDecidedBy());
    }
}
