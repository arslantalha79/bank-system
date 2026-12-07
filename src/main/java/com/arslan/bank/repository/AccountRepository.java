package com.arslan.bank.repository;

import com.arslan.bank.model.Account;

import java.util.List;
import java.util.Optional;

/**
 * <b>Repository:</b> hesapların nerede saklandığını {@code Bank}'tan gizler.
 * Bugün bellekte tutulur; ileride veritabanı kullanan bir uygulama
 * {@code Bank} değişmeden takılabilir (Dependency Inversion).
 */
public interface AccountRepository {

    /** Yeni bir hesabı saklar. Numara zaten kayıtlıysa DuplicateAccountException fırlatır. */
    void save(Account account);

    /** Hesabı numarasıyla arar; bulunamazsa boş Optional döner (null değil). */
    Optional<Account> findByNumber(String accountNumber);

    /** Tüm hesapları kayıt sırasıyla döndürür. */
    List<Account> findAll();
}
