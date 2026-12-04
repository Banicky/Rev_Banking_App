package com.banking.app.dataAccess;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.bson.Document;
import org.bson.conversions.Bson;

import com.banking.app.config.MongoDBConnection;
import com.banking.app.customExceptions.DataAccessException;
import com.banking.app.models.AccountNote;
import com.banking.app.models.NoteCategory;

import java.util.ArrayList;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;

public class AccountNoteDAOImpl implements AccountNoteDAO {

    // Helper method to map a document to an AccountNote object
    private AccountNote mapToNote(Document doc) {
        AccountNote note = new AccountNote();
        note.setNoteId(doc.getObjectId("_id").toHexString());
        note.setAccountId(UUID.fromString(doc.getString("account_id")));
        note.setAuthorEmployeeId(UUID.fromString(doc.getString("author_employee_id")));
        note.setCategory(NoteCategory.valueOf(doc.getString("category")));
        note.setNoteText(doc.getString("note_text"));
        note.setCreatedAt(doc.getDate("created_at").toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        note.setTags(doc.getList("tags", String.class));

        String relatedTx = doc.getString("related_transaction_id");
        if (relatedTx != null) {
            note.setRelatedTransactionId(UUID.fromString(relatedTx));
        }
        return note;
    }

    
    // Helper method to convert LocalDate to Date
    private Date startOfDay(LocalDate date) {
        return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    public AccountNote insert(AccountNote note) {
        try {
            Document doc = new Document()
                .append("account_id", note.getAccountId().toString())
                .append("author_employee_id", note.getAuthorEmployeeId().toString())
                .append("category", note.getCategory().name())
                .append("note_text", note.getNoteText())
                .append("created_at", Date.from(note.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant()))
                .append("tags", note.getTags());

            if (note.getRelatedTransactionId() != null) {
                doc.append("related_transaction_id", note.getRelatedTransactionId().toString());
            }

            var result = MongoDBConnection.getDatabase().getCollection("account_notes").insertOne(doc);
            note.setNoteId(result.getInsertedId().asObjectId().getValue().toHexString());
            return note;

        } catch (RuntimeException e) {
            throw new DataAccessException("Unable to save note", e);
        }
    }

    // Returns a list of all notes for the specific bank account;
    public List<AccountNote> findByAccount(UUID accountId) {
        try {
            List<AccountNote> notes = new ArrayList<>();

            MongoCollection<Document> collection = MongoDBConnection.getDatabase().getCollection("account_notes");
            for (Document doc : collection.find(Filters.eq("account_id", accountId.toString()))
                .sort(Sorts.descending("created_at"))
            ) {
                notes.add(mapToNote(doc));
            }
            return notes;

        } catch (RuntimeException e) {
            throw new DataAccessException("Unable to find notes", e);
        }
    }

    public List<AccountNote> findFiltered(UUID accountId, String tag, UUID authorEmployeeId, LocalDate fromDate, LocalDate toDate) {
        try {
            List<Bson> filters = new ArrayList<>();
            filters.add(Filters.eq("account_id", accountId.toString()));

            if (tag != null) {
                filters.add(Filters.eq("tags", tag));
            }

            if (authorEmployeeId != null) {
                filters.add(Filters.eq("author_employee_id", authorEmployeeId.toString()));
            }

            if (fromDate != null) {
                filters.add(Filters.gte("created_at", startOfDay(fromDate)));
            }

            if (toDate != null) {
                filters.add(Filters.lt("created_at", startOfDay(toDate.plusDays(1))));
            }

            List<AccountNote> notes = new ArrayList<>();
            MongoCollection<Document> collection = MongoDBConnection.getDatabase().getCollection("account_notes");

            // Filters.and() to apply all filters that were added to the list
            for (Document doc : collection.find(Filters.and(filters)).sort(Sorts.descending("created_at"))) {
                notes.add(mapToNote(doc));
            }
            return notes;

        } catch (RuntimeException e) {
            throw new DataAccessException("Unable to filter notes", e);
        }
    }


    public List<AccountNote> findByTags(List<String> tags) {
        try {
            MongoCollection<Document> collection = MongoDBConnection.getDatabase().getCollection("account_notes");
            Bson mongoQuery;
            if (tags.isEmpty()) {
                mongoQuery = new Document();
            } else {
                mongoQuery = Filters.all("tags", tags);
            }

            FindIterable<Document> results = collection.find(mongoQuery).sort(Sorts.descending("created_at"));
            List<AccountNote> accountNoteArr = new ArrayList<>();
            for (Document doc : results) {
                accountNoteArr.add(mapToNote(doc));
            }
            return accountNoteArr;

        } catch (RuntimeException e) {
            throw new DataAccessException("Unable to find notes", e);
        }
    }
}