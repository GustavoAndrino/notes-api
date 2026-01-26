package com.gustavo.notesapi.service;

import com.gustavo.notesapi.dto.CreateNoteRequest;
import com.gustavo.notesapi.dto.UpdateNoteRequest;
import com.gustavo.notesapi.exception.NoteNotFoundException;
import com.gustavo.notesapi.model.Note;
import com.gustavo.notesapi.repository.NoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

public class NoteServiceTest {

    private NoteService service;


    @BeforeEach
    void setUp(){
        NoteRepository fakeRepo = new FakeNoteRepository();
        service = new NoteService(fakeRepo);
    }

    @Test
     void create_shouldAssignIdAndTimestamps(){
        var created = service.create(new CreateNoteRequest("Title 1", "Hello"));

        assertNotNull(created.id());
        assertEquals("Title 1", created.title());
        assertEquals("Hello", created.content());
        assertFalse(created.archived());

        assertNotNull(created.createdAt());
        assertNotNull(created.updatedAt());
        assertEquals(created.createdAt(), created.updatedAt());
    }

    @Test
    void  getById_missing_shoudThrowNotFound(){
        assertThrows(NoteNotFoundException.class, () -> service.getById(999L));
    }

    @Test
    void update_shouldChangeFieldsAndUpdateTimestamp() throws InterruptedException {
        var created = service.create(new CreateNoteRequest("Title 1", "Hello"));

        Thread.sleep(2);

        var updated = service.update(created.id(),
                new UpdateNoteRequest("Title 2", "Good bye", true));

        assertEquals(created.id(), updated.id());
        assertEquals("Title 2", updated.title());
        assertEquals("Good bye", updated.content());
        assertTrue(updated.archived());

        assertEquals(created.createdAt(), updated.createdAt());
        assertTrue(updated.updatedAt().isAfter(created.updatedAt()));
    }

    @Test
    void delete_existing_shouldRemove() {
        var created = service.create(new CreateNoteRequest("To delete", ""));

        service.delete(created.id());

        assertThrows(NoteNotFoundException.class, () -> service.getById(created.id()));
    }

    @Test
    void search_shouldReturnMatchesIgnoringCase() {
        service.create(new CreateNoteRequest("Buy milk", ""));
        service.create(new CreateNoteRequest("BUY eggs", ""));
        service.create(new CreateNoteRequest("Gym plan", ""));

        var results = service.searchByTitle("buy");

        assertEquals(2, results.size());
        assertTrue(results.stream().anyMatch(n -> n.title().equals("Buy milk")));
        assertTrue(results.stream().anyMatch(n -> n.title().equals("BUY eggs")));
    }

    //Same as the normal repo, created here to create faster tests
    private static class FakeNoteRepository implements NoteRepository {

        private final Map<Long, Note> store = new HashMap<>();
        private final AtomicLong idGen = new AtomicLong(0);

        @Override
        public Note save(Note note) {
            if (note.getId() == null) {
                note.setId(idGen.incrementAndGet());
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
            return store.values().stream()
                    .sorted(Comparator.comparing(Note::getId))
                    .toList();
        }

        @Override
        public boolean deleteById(Long id) {
            return store.remove(id) != null;
        }

        @Override
        public List<Note> findByTitleContainsIgnoreCase(String query) {
            if (query == null || query.isBlank()) return List.of();
            String q = query.toLowerCase(Locale.ROOT);

            return store.values().stream()
                    .filter(n -> n.getTitle() != null && n.getTitle().toLowerCase(Locale.ROOT).contains(q))
                    .sorted(Comparator.comparing(Note::getId))
                    .toList();
        }
    }
}
