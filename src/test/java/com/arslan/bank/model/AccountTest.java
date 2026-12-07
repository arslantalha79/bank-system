package com.arslan.bank.model;

import com.arslan.bank.exception.AccountFrozenException;
import com.arslan.bank.exception.InterestAlreadyAppliedException;
import com.arslan.bank.exception.InvalidAmountException;
import com.arslan.bank.exception.ValidationException;
import com.arslan.bank.interest.FixedRateInterestPolicy;
import com.arslan.bank.interest.InterestPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tüm hesap türlerinde ortak olan davranışlar (Account taban sınıfı). */
class AccountTest {

    private static final InterestPolicy ONE_PERCENT = new FixedRateInterestPolicy(new BigDecimal("0.01"));
    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);

    private Customer owner;
    private Account account;

    @BeforeEach
    void setUp() {
        owner = new Customer("C1", "Ömer Talha Arslan");
        account = new SavingsAccount("TR-001", owner, ONE_PERCENT);
    }

    @Test
    void newAccountStartsActiveWithZeroBalance() {
        assertEquals(AccountStatus.ACTIVE, account.getStatus());
        assertEquals(new BigDecimal("0.00"), account.getBalance());
    }

    @Test
    void rejectsBlankAccountNumber() {
        assertThrows(ValidationException.class, () -> new SavingsAccount(" ", owner, ONE_PERCENT));
    }

    @Test
    void rejectsMissingOwner() {
        assertThrows(ValidationException.class, () -> new SavingsAccount("TR-002", null, ONE_PERCENT));
    }

    @Test
    void rejectsMissingInterestPolicy() {
        assertThrows(ValidationException.class, () -> new SavingsAccount("TR-003", owner, null));
    }

    @Test
    void depositIncreasesBalance() {
        account.deposit(new BigDecimal("250.50"), DAY);

        assertEquals(new BigDecimal("250.50"), account.getBalance());
    }

    @Test
    void depositOfZeroIsRejected() {
        assertThrows(InvalidAmountException.class, () -> account.deposit(BigDecimal.ZERO, DAY));
    }

    @Test
    void depositOfNegativeAmountIsRejected() {
        assertThrows(InvalidAmountException.class, () -> account.deposit(new BigDecimal("-10"), DAY));
    }

    @Test
    void depositWithMoreThanTwoDecimalsIsRejected() {
        assertThrows(InvalidAmountException.class, () -> account.deposit(new BigDecimal("10.005"), DAY));
    }

    @Test
    void depositOfNullAmountIsRejected() {
        assertThrows(InvalidAmountException.class, () -> account.deposit(null, DAY));
    }

    @Test
    void depositWithoutDateIsRejected() {
        assertThrows(ValidationException.class, () -> account.deposit(BigDecimal.TEN, null));
    }

    @Test
    void depositToFrozenAccountIsRejected() {
        account.freeze();

        assertThrows(AccountFrozenException.class, () -> account.deposit(BigDecimal.TEN, DAY));
    }

    @Test
    void withdrawFromFrozenAccountIsRejected() {
        account.deposit(new BigDecimal("100"), DAY);
        account.freeze();

        assertThrows(AccountFrozenException.class, () -> account.withdraw(BigDecimal.TEN, DAY));
    }

    @Test
    void freezeChangesStatusToFrozen() {
        account.freeze();

        assertEquals(AccountStatus.FROZEN, account.getStatus());
    }

    @Test
    void freezingAnAlreadyFrozenAccountIsRejected() {
        account.freeze();

        assertThrows(AccountFrozenException.class, account::freeze);
    }

    @Test
    void failedOperationDoesNotChangeBalance() {
        account.deposit(new BigDecimal("100"), DAY);

        assertThrows(InvalidAmountException.class, () -> account.withdraw(new BigDecimal("-5"), DAY));
        assertEquals(new BigDecimal("100.00"), account.getBalance());
    }

    @Test
    void transactionHistoryRecordsOperationsInOrder() {
        account.deposit(new BigDecimal("100"), DAY);
        account.withdraw(new BigDecimal("40"), DAY.plusDays(1));

        List<Transaction> history = account.getTransactionHistory();

        assertEquals(2, history.size());
        assertEquals(TransactionType.DEPOSIT, history.get(0).getType());
        assertEquals(TransactionType.WITHDRAWAL, history.get(1).getType());
        assertEquals(new BigDecimal("60.00"), history.get(1).getBalanceAfter());
        assertEquals(DAY.plusDays(1), history.get(1).getDate());
    }

    @Test
    void newAccountHasEmptyTransactionHistory() {
        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    void transactionHistoryCannotBeModifiedFromOutside() {
        account.deposit(BigDecimal.TEN, DAY);

        List<Transaction> history = account.getTransactionHistory();

        assertThrows(UnsupportedOperationException.class, history::clear);
    }

    @Test
    void applyMonthlyInterestAddsInterestToBalance() {
        account.deposit(new BigDecimal("1000"), DAY);

        BigDecimal interest = account.applyMonthlyInterest(DAY);

        assertEquals(new BigDecimal("10.00"), interest);
        assertEquals(new BigDecimal("1010.00"), account.getBalance());
    }

    @Test
    void applyMonthlyInterestRecordsInterestTransaction() {
        account.deposit(new BigDecimal("1000"), DAY);

        account.applyMonthlyInterest(DAY.plusDays(29));

        Transaction last = account.getTransactionHistory().get(1);
        assertEquals(TransactionType.INTEREST, last.getType());
        assertEquals(new BigDecimal("10.00"), last.getAmount());
        assertEquals(DAY.plusDays(29), last.getDate());
    }

    @Test
    void zeroInterestLeavesBalanceAndHistoryUnchanged() {
        BigDecimal interest = account.applyMonthlyInterest(DAY);

        assertEquals(new BigDecimal("0.00"), interest);
        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    void applyingInterestTwiceInSameMonthIsRejected() {
        account.deposit(new BigDecimal("1000"), DAY);
        account.applyMonthlyInterest(DAY);

        assertThrows(InterestAlreadyAppliedException.class,
                () -> account.applyMonthlyInterest(DAY.plusDays(15)));
    }

    @Test
    void applyingInterestForEarlierMonthIsRejected() {
        account.deposit(new BigDecimal("1000"), DAY);
        account.applyMonthlyInterest(DAY);

        assertThrows(InterestAlreadyAppliedException.class,
                () -> account.applyMonthlyInterest(DAY.minusMonths(1)));
    }

    @Test
    void interestCanBeAppliedAgainInFollowingMonth() {
        account.deposit(new BigDecimal("1000"), DAY);
        account.applyMonthlyInterest(DAY);

        account.applyMonthlyInterest(DAY.plusMonths(1));

        assertEquals(new BigDecimal("1020.10"), account.getBalance());
    }

    @Test
    void applyingInterestToFrozenAccountIsRejected() {
        account.deposit(new BigDecimal("1000"), DAY);
        account.freeze();

        assertThrows(AccountFrozenException.class, () -> account.applyMonthlyInterest(DAY));
    }

    @Test
    void applyingInterestWithoutDateIsRejected() {
        assertThrows(ValidationException.class, () -> account.applyMonthlyInterest(null));
    }

    @Test
    void interestIsDueForNewAccount() {
        assertTrue(account.isInterestDue(DAY));
    }

    @Test
    void interestIsNotDueAgainInSameMonth() {
        account.applyMonthlyInterest(DAY);

        assertFalse(account.isInterestDue(DAY.plusDays(10)));
    }

    @Test
    void interestDueCheckWithoutDateIsRejected() {
        assertThrows(ValidationException.class, () -> account.isInterestDue(null));
    }
}
