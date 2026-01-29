package com.gustavo.notesapi.repository;

import com.gustavo.notesapi.model.Note;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import static java.util.stream.Collectors.toList;

@Repository
public class InMemoryNoteRepository implements NoteRepository {

    private final Map<Long, Note> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    @Override
    public Note save(Note note) {
        if(note.getId() == null){
            note.setId(idGenerator.incrementAndGet());
        }
        store.put(note.getId(), note);
        return note;
    }

    @Override
    public Optional<Note> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Note> findAll() {

        if(store.isEmpty()){
            return List.of();
        }
        return store.values().stream()
                .sorted(Comparator.comparing(Note::getId)).
                toList();
    }

    @Override
    public boolean deleteById(Long id) {
        return store.remove(id) != null;
    }

    @Override
    public List<Note> findByTitleContainsIgnoreCase(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        String q = query.toLowerCase(Locale.ROOT);

        List<Note> results = new ArrayList<>();
        for (Note note : store.values()) {
            String title = note.getTitle();
            if (title != null && title.toLowerCase(Locale.ROOT).contains(q)) {
                results.add(note);
            }
        }

        results.sort(Comparator.comparing(Note::getId));
        return results;
    }
}
