package com.gustavo.notesapi.controller;

import com.gustavo.notesapi.dto.CreateNoteRequest;
import com.gustavo.notesapi.dto.NoteResponse;
import com.gustavo.notesapi.dto.UpdateNoteRequest;
import com.gustavo.notesapi.model.Note;
import com.gustavo.notesapi.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NoteResponse create (@Valid @RequestBody CreateNoteRequest request) {
        return noteService.create(request);
    }

    @GetMapping
    public List<NoteResponse> getAll(@RequestParam(defaultValue = "false") boolean includeArchived){
        return noteService.getAll(includeArchived);
    }

    @GetMapping("/{id}")
    public NoteResponse getById(@PathVariable Long id){
        return noteService.getById(id);
    }

    @GetMapping("/search")
    public List<NoteResponse> search(@RequestParam String title){
        return noteService.searchByTitle(title);
    }

    @PutMapping("/{id}")
    public NoteResponse update(@PathVariable Long id, @Valid @RequestBody UpdateNoteRequest request){
        return noteService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        noteService.delete(id);
    }

}
