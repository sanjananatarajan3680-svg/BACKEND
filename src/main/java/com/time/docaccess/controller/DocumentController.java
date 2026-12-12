package com.time.docaccess.controller;

import com.time.docaccess.dto.AccessRequestResponse;
import com.time.docaccess.dto.DocumentResponse;
import com.time.docaccess.dto.DocumentUpdateRequest;
import com.time.docaccess.dto.DownloadedFile;
import com.time.docaccess.security.AuthUser;
import com.time.docaccess.service.AccessRequestService;
import com.time.docaccess.service.DocumentService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;
    private final AccessRequestService accessRequestService;

    public DocumentController(DocumentService documentService, AccessRequestService accessRequestService) {
        this.documentService = documentService;
        this.accessRequestService = accessRequestService;
    }

    /** USER + ADMIN: list documents with the caller's access status. */
    @GetMapping
    public List<DocumentResponse> list(@AuthenticationPrincipal AuthUser user) {
        return documentService.list(user);
    }

    @GetMapping("/{id}")
    public DocumentResponse get(@PathVariable String id, @AuthenticationPrincipal AuthUser user) {
        return documentService.get(id, user);
    }

    /** ADMIN: upload a document (multipart/form-data: file, title, description, category). */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentResponse upload(@RequestParam("file") MultipartFile file,
                                   @RequestParam("title") String title,
                                   @RequestParam(value = "description", required = false) String description,
                                   @RequestParam(value = "category", required = false) String category,
                                   @AuthenticationPrincipal AuthUser admin) {
        return documentService.upload(file, title, description, category, admin);
    }

    /** ADMIN: edit document metadata. */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public DocumentResponse update(@PathVariable String id,
                                   @Valid @RequestBody DocumentUpdateRequest request,
                                   @AuthenticationPrincipal AuthUser admin) {
        return documentService.update(id, request, admin);
    }

    /** ADMIN: delete a document together with its file and access requests. */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> delete(@PathVariable String id) {
        documentService.delete(id);
        return Map.of("message", "Document deleted");
    }

    /** USER: request access to a document. */
    @PostMapping("/{id}/access-request")
    @PreAuthorize("hasRole('USER')")
    @ResponseStatus(HttpStatus.CREATED)
    public AccessRequestResponse requestAccess(@PathVariable String id, @AuthenticationPrincipal AuthUser user) {
        return accessRequestService.requestAccess(id, user);
    }

    /** USER: only works when the access request is APPROVED. Otherwise 403. */
    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable String id, @AuthenticationPrincipal AuthUser user) {
        DownloadedFile file = documentService.download(id, user);
        String contentType = (file.contentType() == null || file.contentType().isBlank())
                ? MediaType.APPLICATION_OCTET_STREAM_VALUE : file.contentType();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(file.fileName(), StandardCharsets.UTF_8).build().toString())
                .contentType(MediaType.parseMediaType(contentType))
                .contentLength(file.data().length)
                .body(file.data());
    }
}
