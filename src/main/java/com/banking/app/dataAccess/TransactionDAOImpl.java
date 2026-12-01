package com.banking.app.dataAccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.UUID;

import com.banking.app.customExceptions.DataAccessException;
import com.banking.app.models.Transaction;

public class TransactionDAOImpl implements TransactionDAO {

    // Helper method for mapping a record from transactions db table to a Transaction object
    private Transaction mapToTransaction(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setTransactionId(rs.getObject("transaction_id", UUID.class));
        t.setTransactionType(rs.getString("transaction_type"));
        t.setAmount(rs.getBigDecimal("amount"));
        t.setSrcAccountId(rs.getObject("src_account_id", UUID.class));              // null for DEPOSIT
        t.setDestAccountId(rs.getObject("dest_account_id", UUID.class));            // null for WITHDRAWAL
        t.setSrcBalanceAfter(rs.getBigDecimal("src_balance_after"));                // null for DEPOSIT
        t.setDestBalanceAfter(rs.getBigDecimal("dest_balance_after"));              // null for WITHDRAWAL
        t.setInitiatedByCustomerId(rs.getObject("initiated_by_customer_id", UUID.class));
        t.setInitiatedByEmployeeId(rs.getObject("initiated_by_employee_id", UUID.class));
        t.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        return t;
    }
    
    
    public Transaction insert(Connection conn, Transaction transaction) {
        String sql = """
            insert into transactions (transaction_type, amount, dest_account_id, dest_balance_after, initiated_by_customer_id,
                src_account_id, src_balance_after)
            values
            (?, ?, ?, ?, ?, ?, ?)
            returning *
        """;

        Transaction result = null;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, transaction.getTransactionType());
            ps.setBigDecimal(2, transaction.getAmount());
            ps.setObject(3, transaction.getDestAccountId());
            ps.setBigDecimal(4, transaction.getDestBalanceAfter());
            ps.setObject(5, transaction.getInitiatedByCustomerId());
            ps.setObject(6, transaction.getSrcAccountId());
            ps.setBigDecimal(7, transaction.getSrcBalanceAfter());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                result = mapToTransaction(rs);
            }

        } catch (SQLException e) {
            throw new DataAccessException("Unable to insert a new transaction", e);
        }

        return result;
    }

}
