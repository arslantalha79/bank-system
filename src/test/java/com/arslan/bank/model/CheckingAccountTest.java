package com.arslan.bank.model;

import com.arslan.bank.exception.InsufficientFundsException;
import com.arslan.bank.exception.InvalidAmountException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CheckingAccountTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);

    private Customer owner;
    private CheckingAccount account;

    @BeforeEach
    void setUp() {
        owner = new Customer("C1", "Ömer Talha Arslan");
        account = new CheckingAccount("TR-100", owner, new BigDecimal("500"));
        account.deposit(new BigDecimal("1000"), DAY);
    }

    @Test
    void withdrawDecreasesBalance() {
        account.withdraw(new BigDecimal("300"), DAY);

        assertEquals(new BigDecimal("700.00"), account.getBalance());
    }

    @Test
    void withdrawCanUseOverdraftAndGoNegative() {
        account.withdraw(new BigDecimal("1200"), DAY);

        assertEquals(new BigDecimal("-200.00"), account.getBalance());
    }

    @Test
    void withdrawExactlyUpToOverdraftLimitIsAllowed() {
        account.withdraw(new BigDecimal("1500"), DAY);

        assertEquals(new BigDecimal("-500.00"), account.getBalance());
    }

    @Test
    void withdrawBeyondOverdraftLimitIsRejected() {
        assertThrows(InsufficientFundsException.class,
                () -> account.withdraw(new BigDecimal("1500.01"), DAY));
    }

    @Test
    void manyWithdrawalsInSameMonthAreAllowed() {
        assertDoesNotThrow(() -> {
            for (int i = 0; i < 10; i++) {
                account.withdraw(BigDecimal.TEN, DAY);
            }
        });
    }

    @Test
    void negativeOverdraftLimitIsRejected() {
        assertThrows(InvalidAmountException.class,
                () -> new CheckingAccount("TR-101", owner, new BigDecimal("-1")));
    }

    @Test
    void missingOverdraftLimitIsRejected() {
        assertThrows(InvalidAmountException.class,
                () -> new CheckingAccount("TR-102", owner, null));
    }
}
