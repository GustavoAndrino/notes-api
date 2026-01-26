package com.gustavo.notesapi.service;

import com.gustavo.notesapi.dto.CreateNoteRequest;
import com.gustavo.notesapi.dto.NoteResponse;
import com.gustavo.notesapi.dto.UpdateNoteRequest;
import com.gustavo.notesapi.exception.NoteNotFoundException;
import com.gustavo.notesapi.model.Note;
import com.gustavo.notesapi.repository.NoteRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class NoteService {

    private final NoteRepository noteRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    public NoteResponse create(CreateNoteRequest request){
            Note note = new Note(request.title(), request.content());

        Instant now = Instant.now();
        note.setCreatedAt(now);
        note.setUpdatedAt(now);
        note.setArchived(false);

        Note saved = noteRepository.save(note);
        return NoteResponse.from(saved);
    }

    public List<NoteResponse> getAll(boolean includeArchived){
        return noteRepository.findAll().stream()
                .filter(n -> includeArchived || !n.isArchived())
                .map(NoteResponse::from)
                .toList();
    }

    public NoteResponse getById(Long id){
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new NoteNotFoundException(id));

        return NoteResponse.from(note);
    }

    public List<NoteResponse> searchByTitle(String titleQuery) {
        return noteRepository.findByTitleContainsIgnoreCase(titleQuery).stream()
                .map(NoteResponse::from)
                .toList();
    }

    public NoteResponse update(long id, UpdateNoteRequest request) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new NoteNotFoundException(id));

        note.setTitle(request.title());
        note.setContent(request.content());
        note.setArchived(request.archived());
        note.setUpdatedAt(Instant.now());

        Note saved = noteRepository.save(note);
        return NoteResponse.from(saved);
    }

    public void delete(long id) {
        boolean deleted = noteRepository.deleteById(id);
        if (!deleted) {
            throw new NoteNotFoundException(id);
        }
    }
}
