package com.time.docaccess.dto;

import jakarta.validation.constraints.NotBlank;

public record DocumentUpdateRequest(
        @NotBlank(message = "Title is required") String title,
        String description,
        String category) {
}
