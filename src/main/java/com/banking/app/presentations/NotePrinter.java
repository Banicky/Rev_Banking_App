package com.banking.app.presentations;

import java.time.format.DateTimeFormatter;
import java.util.List;

import com.banking.app.models.AccountNote;

// Prints account notes for the employee menu
public class NotePrinter {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private NotePrinter() {
    }

    // Global helper method to display notes to stdout
    public static void print(List<AccountNote> notes) {
        System.out.println("");

        if (notes.isEmpty()) {
            System.out.println("No notes for this account");
            return;
        }

        for (AccountNote note : notes) {
            System.out.printf("[%s] %s%n", note.getCreatedAt().format(DATE_FORMAT), note.getCategory());
            System.out.printf("Author ID: %s%n", note.getAuthorEmployeeId());
            System.out.printf("Note:   %s%n", note.getNoteText());
            System.out.printf("Tags:   %s%n", String.join(", ", note.getTags()));
            if (note.getRelatedTransactionId() != null) {
                System.out.printf("Transaction: %s%n", note.getRelatedTransactionId());
            }
            System.out.println("");
        }
    }
}
