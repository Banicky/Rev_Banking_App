package com.banking.app.dataAccess;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.banking.app.config.PostgresConnection;
import com.banking.app.customExceptions.DataAccessException;
import com.banking.app.models.AccountStatus;
import com.banking.app.models.AccountType;
import com.banking.app.models.BankAccount;

public class BankAccountDAOImpl implements BankAccountDAO {

    // Helper method for mapping a record from accounts db table to a BankAccount object
    private BankAccount mapToAccount(ResultSet rs) throws SQLException {
        BankAccount account = new BankAccount();
        account.setAccountId(rs.getObject("account_id", UUID.class));
        account.setCustomerId(rs.getObject("customer_id", UUID.class));
        account.setAccountNumber(rs.getLong("account_number"));
        account.setAccountType(AccountType.valueOf(rs.getString("acc_type")));
        account.setBalance(rs.getBigDecimal("balance"));
        account.setAccountStatus(AccountStatus.valueOf(rs.getString("account_status")));
        account.setStatusChangedByEmployeeId(rs.getObject("status_changed_by_employee_id", UUID.class));  // null if never changed
        account.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        account.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));
        account.setClosedAt(rs.getObject("closed_at", LocalDateTime.class));  // null unless CLOSED
        return account;
    }


    public BankAccount createAccount(BankAccount account) {

        // ?::account_type essentially casts the value to an account_type inside the database
        // since mapping a java enum to a postgresql enum is a bit wonky
        String sql = """
            insert into accounts (customer_id, acc_type, balance) values
            (?, ?::account_type, ?)
            returning *
        """;
        BankAccount newAccount = null;
        try (Connection conn = PostgresConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, account.getCustomerId());
            ps.setString(2, account.getAccountType().name());
            ps.setBigDecimal(3, account.getBalance());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                newAccount = mapToAccount(rs);
            } 

        } catch (SQLException e) {
            throw new DataAccessException("Unable to create bank account", e);
        }

        return newAccount;
    }


    public List<BankAccount> getAccountsByCustomerId(UUID customerId) {
        String sql = """
            select * from accounts
            where customer_id = ?
            order by created_at
        """;

        List<BankAccount> accountList = new ArrayList<>();

        try (Connection conn = PostgresConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, customerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                accountList.add(mapToAccount(rs));
            }

        } catch (SQLException e) {
            throw new DataAccessException("Unable to retrieve customer's account records", e);
        }

        return accountList;
    }


    public Optional<BankAccount> getAccountByNumber(long accountNumber) {
        String sql = """
            select * from accounts
            where account_number = ?
        """;

        try (Connection conn = PostgresConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapToAccount(rs));
            }

        } catch (SQLException e) {
            throw new DataAccessException("Unable to retrieve account by account number", e);
        }

        return Optional.empty();
    }


    public int close(long accountNumber, AccountStatus newStatus) {
        String sql = """
            update accounts
            set account_status = ?::account_status, closed_at = current_timestamp
            where account_number = ?
        """;

        int rowsUpdated = 0;
        try (Connection conn = PostgresConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus.name());
            ps.setLong(2, accountNumber);
            rowsUpdated = ps.executeUpdate();

        } catch (SQLException e) {
            throw new DataAccessException("Unable to update account", e);
        }

        return rowsUpdated;
    }


    public int updateBalance(Connection conn, UUID accountId, BigDecimal newBalance) {
        String sql = """
            update accounts
            set balance = ?
            where account_id = ?
        """;

        int rowsUpdated = 0;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, newBalance);
            ps.setObject(2, accountId);
            rowsUpdated = ps.executeUpdate();

        } catch (SQLException e) {
            throw new DataAccessException("Unable to update balance", e);
        }

        return rowsUpdated;
    }
    
}
