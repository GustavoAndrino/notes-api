package com.gustavo.notesapi.model;

import java.time.Instant;

public class Note {
    private Long id;
    private String title;
    private String content;
    private Instant createdAt;
    private Instant updatedAt;
    private Boolean archived;

    public Note() {
    }

    public Note(String title, String content) {
        setTitle(title);
        setContent(content);
        this.archived = false;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getContent() {
        return content;
    }

    public boolean isArchived(){
        return archived;
    }

    public void setId(Long id){
        this.id = id;
    }

    public void setTitle(String title) {
        if(title == null || title.isBlank()){
            throw new IllegalArgumentException("Title cannot be blank!");
        }
        this.title = title.trim();
    }

    public void setContent(String content) {
        this.content = (content == null) ? "" : content;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setArchived(boolean archived){
        this.archived = archived;
    }

    @Override
    public String toString() {
        return "Note{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", archived=" + archived +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
