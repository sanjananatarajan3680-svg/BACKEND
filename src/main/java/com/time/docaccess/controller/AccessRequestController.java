package com.time.docaccess.controller;

import com.time.docaccess.dto.AccessRequestResponse;
import com.time.docaccess.model.RequestStatus;
import com.time.docaccess.security.AuthUser;
import com.time.docaccess.service.AccessRequestService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/access-requests")
public class AccessRequestController {

    private final AccessRequestService accessRequestService;

    public AccessRequestController(AccessRequestService accessRequestService) {
        this.accessRequestService = accessRequestService;
    }

    /** USER: my own requests. */
    @GetMapping("/my")
    @PreAuthorize("hasRole('USER')")
    public List<AccessRequestResponse> mine(@AuthenticationPrincipal AuthUser user) {
        return accessRequestService.myRequests(user);
    }

    /** ADMIN: all requests, optional ?status=PENDING|APPROVED|REJECTED. */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<AccessRequestResponse> all(@RequestParam(value = "status", required = false) String status) {
        RequestStatus parsed = null;
        if (status != null && !status.isBlank()) {
            try {
                parsed = RequestStatus.valueOf(status.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "status must be PENDING, APPROVED or REJECTED");
            }
        }
        return accessRequestService.listAll(parsed);
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public AccessRequestResponse approve(@PathVariable String id, @AuthenticationPrincipal AuthUser admin) {
        return accessRequestService.decide(id, true, admin);
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public AccessRequestResponse reject(@PathVariable String id, @AuthenticationPrincipal AuthUser admin) {
        return accessRequestService.decide(id, false, admin);
    }
}
