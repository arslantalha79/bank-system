package com.arslan.bank.model;

import com.arslan.bank.exception.InsufficientFundsException;
import com.arslan.bank.exception.WithdrawalLimitExceededException;
import com.arslan.bank.interest.InterestPolicy;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Tasarruf hesabı: bakiye eksiye düşemez ve aynı takvim ayında
 * en fazla {@value #MAX_MONTHLY_WITHDRAWALS} para çıkışı (çekim ya da giden transfer) yapılabilir.
 */
public class SavingsAccount extends Account {

    public static final int MAX_MONTHLY_WITHDRAWALS = 3;

    public SavingsAccount(String accountNumber, Customer owner, InterestPolicy interestPolicy) {
        super(accountNumber, owner, interestPolicy);
    }

    @Override
    protected void checkWithdrawalRules(BigDecimal amount, LocalDate date) {
        if (countWithdrawalsInMonth(date) >= MAX_MONTHLY_WITHDRAWALS) {
            throw new WithdrawalLimitExceededException(
                    "Tasarruf hesabında aylık çekim sınırı (" + MAX_MONTHLY_WITHDRAWALS + ") aşıldı");
        }
        if (amount.compareTo(getBalance()) > 0) {
            throw new InsufficientFundsException(
                    "Tasarruf hesabı eksiye düşemez. İstenen: " + amount + ", bakiye: " + getBalance());
        }
    }
}
