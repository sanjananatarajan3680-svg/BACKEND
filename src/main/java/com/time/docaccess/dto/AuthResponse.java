package com.time.docaccess.dto;

import com.time.docaccess.model.Role;

public record AuthResponse(String token, String id, String name, String email, Role role) {
}
