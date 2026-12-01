package com.banking.app.dataAccess;

import java.sql.Connection;

import com.banking.app.models.Transaction;

public interface TransactionDAO {
    
    Transaction insert(Connection conn, Transaction transaction);

}
