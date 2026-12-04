package com.banking.app.dataAccess;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.banking.app.models.AccountNote;

public interface AccountNoteDAO {
    AccountNote insert(AccountNote note);

    List<AccountNote> findByAccount(UUID accountId);

    List<AccountNote> findFiltered(UUID accountId, String tag, UUID authorEmployeeId, LocalDate fromDate, LocalDate toDate);

    List<AccountNote> findByTags(List<String> tags);
}
