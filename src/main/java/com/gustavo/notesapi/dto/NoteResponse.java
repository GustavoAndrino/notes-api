package com.gustavo.notesapi.dto;

import java.time.Instant;

import com.gustavo.notesapi.model.Note;

public record NoteResponse(
        Long id,
        String title,
        String content,
        boolean archived,
        Instant createdAt,
        Instant updatedAt
) {
    public static NoteResponse from(Note note) {
        return new NoteResponse(
                note.getId(),
                note.getTitle(),
                note.getContent(),
                note.isArchived(),
                note.getCreatedAt(),
                note.getUpdatedAt()
        );
    }
}
