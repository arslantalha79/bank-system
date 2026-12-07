package com.arslan.bank.factory;

import com.arslan.bank.exception.ValidationException;
import com.arslan.bank.interest.FixedRateInterestPolicy;
import com.arslan.bank.interest.InterestPolicy;
import com.arslan.bank.model.Account;
import com.arslan.bank.model.CheckingAccount;
import com.arslan.bank.model.Customer;
import com.arslan.bank.model.SavingsAccount;

import java.math.BigDecimal;

/**
 * Bankanın standart ürün kuralları: vadesiz hesap düşük faiz ve ek hesap limiti,
 * tasarruf hesabı yüksek faiz ve ek hesapsız.
 */
public final class DefaultAccountFactory implements AccountFactory {

    /** Vadesiz hesap aylık faiz oranı: %0,1 */
    public static final BigDecimal CHECKING_MONTHLY_RATE = new BigDecimal("0.001");
    /** Tasarruf hesabı aylık faiz oranı: %1,5 */
    public static final BigDecimal SAVINGS_MONTHLY_RATE = new BigDecimal("0.015");
    /** Vadesiz hesap ek hesap limiti */
    public static final BigDecimal CHECKING_OVERDRAFT_LIMIT = new BigDecimal("1000.00");

    private final InterestPolicy checkingInterest = new FixedRateInterestPolicy(CHECKING_MONTHLY_RATE);
    private final InterestPolicy savingsInterest = new FixedRateInterestPolicy(SAVINGS_MONTHLY_RATE);

    @Override
    public Account create(AccountType type, String accountNumber, Customer owner) {
        if (type == null) {
            throw new ValidationException("Hesap türü boş olamaz");
        }
        return switch (type) {
            case CHECKING -> new CheckingAccount(accountNumber, owner, CHECKING_OVERDRAFT_LIMIT, checkingInterest);
            case SAVINGS -> new SavingsAccount(accountNumber, owner, savingsInterest);
        };
    }
}
