package com.time.docaccess.service;

import com.time.docaccess.dto.DocumentResponse;
import com.time.docaccess.dto.DocumentUpdateRequest;
import com.time.docaccess.dto.DownloadedFile;
import com.time.docaccess.model.AccessRequest;
import com.time.docaccess.model.DocumentFile;
import com.time.docaccess.model.RequestStatus;
import com.time.docaccess.model.Role;
import com.time.docaccess.model.SecureDocument;
import com.time.docaccess.repository.AccessRequestRepository;
import com.time.docaccess.repository.DocumentFileRepository;
import com.time.docaccess.repository.SecureDocumentRepository;
import com.time.docaccess.security.AuthUser;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DocumentService {

    private final SecureDocumentRepository documentRepository;
    private final DocumentFileRepository fileRepository;
    private final AccessRequestRepository accessRequestRepository;

    public DocumentService(SecureDocumentRepository documentRepository,
                           DocumentFileRepository fileRepository,
                           AccessRequestRepository accessRequestRepository) {
        this.documentRepository = documentRepository;
        this.fileRepository = fileRepository;
        this.accessRequestRepository = accessRequestRepository;
    }

    // ---------------- listing ----------------

    public List<DocumentResponse> list(AuthUser user) {
        Map<String, RequestStatus> statusByDocument = new HashMap<>();
        if (user.role() == Role.USER) {
            for (AccessRequest r : accessRequestRepository.findByUserIdOrderByRequestedAtDesc(user.id())) {
                statusByDocument.put(r.getDocumentId(), r.getStatus());
            }
        }
        return documentRepository.findAll(Sort.by(Sort.Direction.DESC, "uploadedAt")).stream()
                .map(d -> toResponse(d, user, statusByDocument.get(d.getId())))
                .toList();
    }

    public DocumentResponse get(String id, AuthUser user) {
        SecureDocument doc = findOrThrow(id);
        RequestStatus status = null;
        if (user.role() == Role.USER) {
            status = accessRequestRepository.findByUserIdAndDocumentId(user.id(), id)
                    .map(AccessRequest::getStatus).orElse(null);
        }
        return toResponse(doc, user, status);
    }

    // ---------------- admin: upload / update / delete ----------------

    public DocumentResponse upload(MultipartFile file, String title, String description,
                                   String category, AuthUser admin) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A non-empty file is required");
        }
        if (title == null || title.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title is required");
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not read the uploaded file");
        }

        SecureDocument doc = documentRepository.save(SecureDocument.builder()
                .title(title.trim())
                .description(description)
                .category(category)
                .fileName(file.getOriginalFilename() == null ? "document" : file.getOriginalFilename())
                .contentType(file.getContentType() == null ? "application/octet-stream" : file.getContentType())
                .fileSize(file.getSize())
                .uploadedById(admin.id())
                .uploadedByName(admin.name())
                .uploadedAt(Instant.now())
                .build());
        try {
            fileRepository.save(new DocumentFile(doc.getId(), bytes));
        } catch (RuntimeException e) {
            documentRepository.deleteById(doc.getId());   // never keep metadata without a file
            throw e;
        }
        return toResponse(doc, admin, null);
    }

    public DocumentResponse update(String id, DocumentUpdateRequest req, AuthUser admin) {
        SecureDocument doc = findOrThrow(id);
        doc.setTitle(req.title().trim());
        doc.setDescription(req.description());
        doc.setCategory(req.category());
        return toResponse(documentRepository.save(doc), admin, null);
    }

    public void delete(String id) {
        findOrThrow(id);
        accessRequestRepository.deleteByDocumentId(id);
        fileRepository.deleteById(id);
        documentRepository.deleteById(id);
    }

    // ---------------- download (CRITICAL BUSINESS RULE) ----------------

    /**
     * Only an APPROVED access request (read from the database at this very moment) allows a USER
     * to download. No request / PENDING / REJECTED -> 403. Admins manage the documents and may
     * download them without a request.
     */
    public DownloadedFile download(String id, AuthUser user) {
        SecureDocument doc = findOrThrow(id);

        if (user.role() != Role.ADMIN) {
            boolean approved = accessRequestRepository.findByUserIdAndDocumentId(user.id(), id)
                    .map(r -> r.getStatus() == RequestStatus.APPROVED)
                    .orElse(false);
            if (!approved) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Access to this document has not been approved");
            }
        }

        DocumentFile file = fileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "File content not found"));
        return new DownloadedFile(doc.getFileName(), doc.getContentType(), file.getData());
    }

    // ---------------- helpers ----------------

    private SecureDocument findOrThrow(String id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found"));
    }

    private DocumentResponse toResponse(SecureDocument d, AuthUser viewer, RequestStatus status) {
        boolean admin = viewer.role() == Role.ADMIN;
        String accessStatus = admin ? "ADMIN" : (status == null ? "NOT_REQUESTED" : status.name());
        boolean downloadable = admin || status == RequestStatus.APPROVED;
        return new DocumentResponse(d.getId(), d.getTitle(), d.getDescription(), d.getCategory(),
                d.getFileName(), d.getContentType(), d.getFileSize(), d.getUploadedByName(),
                d.getUploadedAt(), accessStatus, downloadable);
    }
}
