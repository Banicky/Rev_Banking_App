package com.banking.app.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.bson.conversions.Bson;

import com.banking.app.PasswordHasher;
import com.banking.app.customExceptions.AccountNotActiveException;
import com.banking.app.customExceptions.DataAccessException;
import com.banking.app.customExceptions.NoteSaveException;
import com.banking.app.customExceptions.RestrictedAccessException;
import com.banking.app.dataAccess.AccountNoteDAO;
import com.banking.app.dataAccess.CustomerDAO;
import com.banking.app.dataAccess.EmployeeDAO;
import com.banking.app.models.AccountNote;
import com.banking.app.models.BankAccount;
import com.banking.app.models.Customer;
import com.banking.app.models.Employee;
import com.banking.app.models.NoteCategory;
import com.banking.app.models.Transaction;
import com.banking.app.models.TransactionType;


public class EmployeeService {

    private EmployeeDAO employeeDao;
    private CustomerDAO customerDao;
    private BankAccountService bankAccountService;
    private AccountNoteDAO noteDao;

    public EmployeeService(
        EmployeeDAO employeeDao,
        CustomerDAO customerDao,
        BankAccountService bankAccountService,
        AccountNoteDAO noteDao
    )
    {
        this.employeeDao = employeeDao;
        this.customerDao = customerDao;
        this.bankAccountService = bankAccountService;
        this.noteDao = noteDao;
    }


    public Optional<Employee> login(String email, String password) {
        if (email.isBlank() || password.isBlank()) {
            throw new IllegalArgumentException("Fields cannot be blank");
        }
        email = email.strip();

        Optional<Employee> potentialEmployee = employeeDao.getEmployeeByEmail(email);
        if (potentialEmployee.isPresent()) {
            Employee employee = potentialEmployee.get();
            if (!employee.isActive()) {
                return Optional.empty();
            }

            if (PasswordHasher.checkPassword(password, employee.getHashedPassword())) {
                return potentialEmployee;
            }
        } 

        return Optional.empty();
    }


    // Returns a customer object after looking up its record
    public Optional<Customer> searchCustomerByEmail(Employee employee, String email) {
        requireEmployee(employee);

        if (email.isBlank()) {
            throw new IllegalArgumentException("Fields cannot be blank");
        }

        return customerDao.getCustomerByEmail(email);
    }

    // Gets all accounts and balances for a customer
    public List<BankAccount> getCustomerAccounts(Employee employee, Customer customer) {
        requireEmployee(employee);
        return bankAccountService.getAllAccounts(customer);
    }

    // Gets a single customer account
    public BankAccount getOneCustomerAccount(Employee employee, Customer customer, long accountNumber) {
        requireEmployee(employee);
        return bankAccountService.getAccount(customer, accountNumber);
    }

    // Uses same transaction querying system as BankAccountService
    public List<Transaction> getAccountTransactions(Employee employee, Customer customer, long accountNumber,
        TransactionType type, LocalDate fromDate, LocalDate toDate
    ) {
        requireEmployee(employee);
        return bankAccountService.getTransactionHistory(customer, accountNumber, type, fromDate, toDate);
    }


    // Helper method to trim, lowercase, spaces conver to hyphens, drop duplicates, reject blanks, require at least one
    // LinkedHashSet used here to prevent duplicate tags as well
    private List<String> normalizeTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            throw new IllegalArgumentException("At least one tag is required");
        }
        Set<String> clean = new LinkedHashSet<>();
        for (String tag : tags) {
            if (tag == null || tag.isBlank()) {
                throw new IllegalArgumentException("Tags cannot be blank");
            }
            clean.add(tag.strip().toLowerCase().replaceAll("\\s+", "-"));
        }
        return new ArrayList<>(clean);
    }


    public Transaction wireTransfer(Employee employee, long srcAccountNumber, long destAccountNumber,
        BigDecimal amount, String noteText, List<String> tags
    ) {
        requireEmployee(employee);

        if (noteText == null || noteText.isBlank()) {
            throw new IllegalArgumentException("A note is required for wire transfers");
        }
        List<String> cleanTags = normalizeTags(tags);

        Transaction saved = bankAccountService.wireTransfer(employee, srcAccountNumber, destAccountNumber, amount);

        try {
            AccountNote note = new AccountNote();
            note.setAccountId(saved.getSrcAccountId());
            note.setAuthorEmployeeId(employee.getEmployeeId());
            note.setCategory(NoteCategory.WIRE_TRANSFER);
            note.setNoteText(noteText.strip());
            note.setCreatedAt(LocalDateTime.now());
            note.setRelatedTransactionId(saved.getTransactionId());
            note.setTags(cleanTags);
            noteDao.insert(note);

        } catch (DataAccessException e) {
            throw new NoteSaveException(
                "Wire transfer completed, but the note could not be saved. Please re-enter the note.", saved, e);
        }

        return saved;
    }

    public void freezeAccount(Employee employee, long accountNumber) {
        requireEmployee(employee);
        bankAccountService.freezeAccount(employee, accountNumber);
    }

    // noteText required, same note error handling as wireTransfer
    public void unfreezeAccount(Employee employee, long accountNumber, String noteText, List<String> tags) {
        requireEmployee(employee);

        if (noteText == null || noteText.isBlank()) {
            throw new IllegalArgumentException("Note must be provided");
        }

        List<String> cleanTags = normalizeTags(tags);

        BankAccount account = bankAccountService.getAccountByNumber(accountNumber);
        bankAccountService.unfreezeAccount(employee, accountNumber);

        try {
            AccountNote note = new AccountNote();
            note.setAccountId(account.getAccountId());
            note.setAuthorEmployeeId(employee.getEmployeeId());
            note.setCategory(NoteCategory.GENERAL);
            note.setNoteText(noteText.strip());
            note.setCreatedAt(LocalDateTime.now());
            note.setTags(cleanTags);
            noteDao.insert(note);

        } catch (DataAccessException e) {
            throw new NoteSaveException("Note could not be saved but account still successfully unfrozen", null, e);
        }
    }

    // Inserts an AccountNote object with filled in data, into db
    // Returns the same AccountNote object with an _id field filled it by MongoDB
    public AccountNote addNote(Employee employee, long accountNumber, NoteCategory category,
        String noteText, List<String> tags
    ) {
        requireEmployee(employee);
        if (noteText == null || noteText.isBlank()) {
            throw new IllegalArgumentException("Note must be provided");
        }

        if (category == null) {
            throw new IllegalArgumentException("Invalid category");
        }

        tags = normalizeTags(tags);

        BankAccount account = bankAccountService.getAccountByNumber(accountNumber);
        AccountNote note = new AccountNote();
        note.setAccountId(account.getAccountId());
        note.setAuthorEmployeeId(employee.getEmployeeId());
        note.setCategory(category);
        note.setNoteText(noteText.strip());
        note.setCreatedAt(LocalDateTime.now());
        note.setTags(tags);

        return noteDao.insert(note);
    }


    public AccountNote flagSuspiciousActivity(Employee employee, long accountNumber,
        String noteText, UUID relatedTransactionId
    ) {
        requireEmployee(employee);

        if (noteText == null || noteText.isBlank()) {
            throw new IllegalArgumentException("Note must be provided");
        }


        BankAccount account = bankAccountService.getAccountByNumber(accountNumber);

        // If relatedTransactionId provided, check to make sure that transaction actually
        // belongs to the account that's being flagged
        boolean valid = false;
        if (relatedTransactionId != null) {
            List<Transaction> allTransactions = bankAccountService.getAllTransactions(account.getAccountId());
            for (Transaction t : allTransactions) {
                if (relatedTransactionId.equals(t.getTransactionId())) {
                    valid = true;
                }
            }
            if (valid == false) {
                throw new IllegalArgumentException("Transaction does not belong to this account");
            }
        }

        List<String> tags = List.of("suspicious-activity");
        tags = normalizeTags(tags);

        AccountNote note = new AccountNote();
        note.setAccountId(account.getAccountId());
        note.setAuthorEmployeeId(employee.getEmployeeId());
        note.setCategory(NoteCategory.SUSPICIOUS_ACTIVITY);
        note.setNoteText(noteText.strip());
        note.setCreatedAt(LocalDateTime.now());
        note.setTags(tags);
        note.setRelatedTransactionId(relatedTransactionId);

        return noteDao.insert(note);
    }


    public List<AccountNote> getAccountNotes(Employee employee, long accountNumber) {
        requireEmployee(employee);
        BankAccount account = bankAccountService.getAccountByNumber(accountNumber);
        return noteDao.findByAccount(account.getAccountId());
    }


    public List<AccountNote> getFilteredAccountNotes(Employee employee, long accountNumber,
        String tag, UUID authorEmployeeId, LocalDate fromDate, LocalDate toDate
    ) {
        requireEmployee(employee);

        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("From-date cannot be after To-date");
        }

        // normalizeTag() already checks if it's null or blank but it
        // throws an exception because previous methods require tags
        // this feature doesn't require tag so we make an exception here
        if (tag == null || tag.isBlank()) {
            tag = null;
        } else {
            tag = normalizeTags(List.of(tag)).get(0);
        }

        BankAccount account = bankAccountService.getAccountByNumber(accountNumber);
        return noteDao.findFiltered(account.getAccountId(), tag, authorEmployeeId, fromDate, toDate);
    }


    // Used for searching notes across all customer accounts
    // Supports tag filters as an option
    public List<AccountNote> getNotes(Employee employee, List<String> tags) {
        requireEmployee(employee);

        List<String> nonBlankTags = new ArrayList<>();
        for (String v : tags) {
            if (!v.isBlank()) {
                nonBlankTags.add(v);
            }
        }

        tags = nonBlankTags.isEmpty() ? List.of() : normalizeTags(nonBlankTags);
        return noteDao.findByTags(tags);
    }

    
    // Check if employee account is null or inactive
    private void requireEmployee(Employee employee) {
        if (employee == null || !employee.isActive()) {
            throw new RestrictedAccessException("Employee access only", null);
        }
    }

}
