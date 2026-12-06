package com.arslan.bank.model;

import com.arslan.bank.exception.InsufficientFundsException;
import com.arslan.bank.exception.WithdrawalLimitExceededException;
import com.arslan.bank.interest.FixedRateInterestPolicy;
import com.arslan.bank.interest.InterestPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SavingsAccountTest {

    private static final InterestPolicy ONE_PERCENT = new FixedRateInterestPolicy(new BigDecimal("0.01"));
    private static final LocalDate DECEMBER_1 = LocalDate.of(2026, 12, 1);

    private SavingsAccount account;

    @BeforeEach
    void setUp() {
        account = new SavingsAccount("TR-200", new Customer("C1", "Ömer Talha Arslan"), ONE_PERCENT);
        account.deposit(new BigDecimal("1000"), DECEMBER_1);
    }

    @Test
    void withdrawDecreasesBalance() {
        account.withdraw(new BigDecimal("250"), DECEMBER_1);

        assertEquals(new BigDecimal("750.00"), account.getBalance());
    }

    @Test
    void withdrawingWholeBalanceIsAllowed() {
        account.withdraw(new BigDecimal("1000"), DECEMBER_1);

        assertEquals(new BigDecimal("0.00"), account.getBalance());
    }

    @Test
    void withdrawMoreThanBalanceIsRejected() {
        assertThrows(InsufficientFundsException.class,
                () -> account.withdraw(new BigDecimal("1000.01"), DECEMBER_1));
    }

    @Test
    void fourthWithdrawalInSameMonthIsRejected() {
        account.withdraw(BigDecimal.TEN, DECEMBER_1);
        account.withdraw(BigDecimal.TEN, DECEMBER_1.plusDays(5));
        account.withdraw(BigDecimal.TEN, DECEMBER_1.plusDays(10));

        assertThrows(WithdrawalLimitExceededException.class,
                () -> account.withdraw(BigDecimal.TEN, DECEMBER_1.plusDays(20)));
    }

    @Test
    void withdrawalLimitResetsInNextMonth() {
        account.withdraw(BigDecimal.TEN, DECEMBER_1);
        account.withdraw(BigDecimal.TEN, DECEMBER_1);
        account.withdraw(BigDecimal.TEN, DECEMBER_1);

        account.withdraw(BigDecimal.TEN, LocalDate.of(2027, 1, 2));

        assertEquals(new BigDecimal("960.00"), account.getBalance());
    }

    @Test
    void sameMonthOfDifferentYearDoesNotCountTowardsLimit() {
        account.withdraw(BigDecimal.TEN, LocalDate.of(2025, 12, 5));
        account.withdraw(BigDecimal.TEN, LocalDate.of(2025, 12, 6));
        account.withdraw(BigDecimal.TEN, LocalDate.of(2025, 12, 7));

        account.withdraw(BigDecimal.TEN, DECEMBER_1);

        assertEquals(new BigDecimal("960.00"), account.getBalance());
    }
}
