package com.gustavo.notesapi.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateNoteRequest(
        @NotBlank String title,
        String content,
        boolean archived
) {}
