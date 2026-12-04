package com.banking.app.dataAccess;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.UUID;
import java.util.List;

import com.banking.app.models.Transaction;
import com.banking.app.models.TransactionType;

public interface TransactionDAO {
    
    Transaction insert(Connection conn, Transaction transaction);

    List<Transaction> getAllTransactions(UUID accountId);

    // US-17: any filter left null is not applied. toDate is inclusive.
    List<Transaction> getFilteredTransactions(UUID accountId, TransactionType type, LocalDate fromDate, LocalDate toDate);

}
