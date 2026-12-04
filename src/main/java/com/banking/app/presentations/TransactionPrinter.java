package com.banking.app.presentations;

import com.banking.app.models.Transaction;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

// Shared transaction history table used by CustomerMenu and EmployeeMenu
public class TransactionPrinter {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // accountId is the account being viewed. 
    // Money out represented by "-"
    // Money in represented by "+"
    public static void print(List<Transaction> transactions, UUID accountId) {
        System.out.printf("%-17s %-14s %-14s %-14s%n", "Date", "Type", "Amount", "Balance After");

        for (Transaction t : transactions) {
                boolean outgoing = accountId.equals(t.getSrcAccountId());
                BigDecimal balanceAfter = outgoing ? t.getSrcBalanceAfter() : t.getDestBalanceAfter();
                String amount = (outgoing ? "-" : "+") + String.format("$%,.2f", t.getAmount());

                System.out.printf("%-17s %-14s %-14s $%,-13.2f%n",
                    t.getCreatedAt().format(DATE_FMT), t.getTransactionType(), amount, balanceAfter);
            }
    }

    // Employee menu should have option to see transaction ids so we method overload
    public static void print(List<Transaction> transactions, UUID accountId, boolean showIds) {
        System.out.printf("%-17s %-14s %-14s %-16s %-36s%n", "Date", "Type", "Amount", "Balance After", "Transaction_ID");

        for (Transaction t : transactions) {
                boolean outgoing = accountId.equals(t.getSrcAccountId());
                BigDecimal balanceAfter = outgoing ? t.getSrcBalanceAfter() : t.getDestBalanceAfter();
                String amount = (outgoing ? "-" : "+") + String.format("$%,.2f", t.getAmount());

                System.out.printf("%-17s %-14s %-14s $%,-15.2f %s%n",
                    t.getCreatedAt().format(DATE_FMT), t.getTransactionType(), amount, balanceAfter, t.getTransactionId());
            }
    }

}
