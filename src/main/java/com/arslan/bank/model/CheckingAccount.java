package com.arslan.bank.model;

import com.arslan.bank.exception.InsufficientFundsException;
import com.arslan.bank.exception.InvalidAmountException;
import com.arslan.bank.interest.InterestPolicy;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Vadesiz hesap: çekim sayısı sınırsızdır ve bakiye,
 * tanımlı ek hesap (overdraft) limiti kadar eksiye düşebilir.
 */
public class CheckingAccount extends Account {

    private final BigDecimal overdraftLimit;

    public CheckingAccount(String accountNumber, Customer owner, BigDecimal overdraftLimit,
                           InterestPolicy interestPolicy) {
        super(accountNumber, owner, interestPolicy);
        if (overdraftLimit == null || overdraftLimit.signum() < 0) {
            throw new InvalidAmountException("Ek hesap limiti negatif ya da boş olamaz");
        }
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    protected void checkWithdrawalRules(BigDecimal amount, LocalDate date) {
        BigDecimal available = getBalance().add(overdraftLimit);
        if (amount.compareTo(available) > 0) {
            throw new InsufficientFundsException(
                    "Kullanılabilir bakiye yetersiz. İstenen: " + amount + ", kullanılabilir: " + available);
        }
    }

    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }
}
