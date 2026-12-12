package com.time.docaccess.security;

import com.time.docaccess.model.Role;

/** Authenticated principal placed in the SecurityContext for every valid JWT. */
public record AuthUser(String id, String name, String email, Role role) {
}
