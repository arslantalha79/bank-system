package com.arslan.bank.repository;

import com.arslan.bank.exception.DuplicateAccountException;
import com.arslan.bank.exception.ValidationException;
import com.arslan.bank.model.Account;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Hesapları bellekte, kayıt sırasını koruyarak tutar. */
public final class InMemoryAccountRepository implements AccountRepository {

    private final Map<String, Account> accounts = new LinkedHashMap<>();

    @Override
    public void save(Account account) {
        if (account == null) {
            throw new ValidationException("Kaydedilecek hesap boş olamaz");
        }
        if (accounts.containsKey(account.getAccountNumber())) {
            throw new DuplicateAccountException("Bu numarayla bir hesap zaten var: " + account.getAccountNumber());
        }
        accounts.put(account.getAccountNumber(), account);
    }

    @Override
    public Optional<Account> findByNumber(String accountNumber) {
        return Optional.ofNullable(accounts.get(accountNumber));
    }

    @Override
    public List<Account> findAll() {
        return List.copyOf(accounts.values());
    }
}
