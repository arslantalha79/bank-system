package com.arslan.bank.factory;

import com.arslan.bank.model.Account;
import com.arslan.bank.model.Customer;

/**
 * <b>Factory:</b> hesap türüne göre doğru {@link Account} alt sınıfını, kendi
 * kurallarıyla (faiz oranı, ek hesap limiti) yapılandırılmış olarak üretir.
 * {@code Bank} somut hesap sınıflarını tanımaz, yalnızca bu arayüzü kullanır.
 */
public interface AccountFactory {

    Account create(AccountType type, String accountNumber, Customer owner);
}
