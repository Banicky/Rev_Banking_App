package com.banking.app.dataAccess;

import java.time.ZoneId;
import java.util.Date;

import org.bson.Document;

import com.banking.app.config.MongoDBConnection;
import com.banking.app.customExceptions.DataAccessException;
import com.banking.app.models.AccountNote;

public class AccountNoteDAOImpl implements AccountNoteDAO {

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
}