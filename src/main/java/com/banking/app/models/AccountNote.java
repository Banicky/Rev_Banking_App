package com.banking.app.models;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

// Maps to the account_notes MongoDB collection
public class AccountNote {
    private String noteId;                  // Mongo ObjectId as hex string
    private UUID accountId;
    private UUID authorEmployeeId;
    private NoteCategory category;
    private String noteText;
    private LocalDateTime createdAt;
    private UUID relatedTransactionId;      
    private List<String> tags;              

    public String getNoteId() {
        return noteId;
    }
    public void setNoteId(String noteId) {
        this.noteId = noteId;
    }
    public UUID getAccountId() {
        return accountId;
    }
    public void setAccountId(UUID accountId) {
        this.accountId = accountId;
    }
    public UUID getAuthorEmployeeId() {
        return authorEmployeeId;
    }
    public void setAuthorEmployeeId(UUID authorEmployeeId) {
        this.authorEmployeeId = authorEmployeeId;
    }
    public NoteCategory getCategory() {
        return category;
    }
    public void setCategory(NoteCategory category) {
        this.category = category;
    }
    public String getNoteText() {
        return noteText;
    }
    public void setNoteText(String noteText) {
        this.noteText = noteText;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    public UUID getRelatedTransactionId() {
        return relatedTransactionId;
    }
    public void setRelatedTransactionId(UUID relatedTransactionId) {
        this.relatedTransactionId = relatedTransactionId;
    }
    public List<String> getTags() {
        return tags;
    }
    public void setTags(List<String> tags) {
        this.tags = tags;
    }
}
