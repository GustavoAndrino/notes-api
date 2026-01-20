package com.gustavo.notesapi.repository;

import java.util.List;
import java.util.Optional;

import com.gustavo.notesapi.model.Note;

public interface NoteRepository {

    Note save(Note note);

    Optional<Note> findById(Long id);

    List<Note> findAll();

    boolean deleteById(Long id);

    List<Note> findByTitleContainsIgnoreCase(String query);
}
