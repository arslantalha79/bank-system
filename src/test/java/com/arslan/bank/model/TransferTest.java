package com.arslan.bank.model;

import com.arslan.bank.exception.AccountFrozenException;
import com.arslan.bank.exception.InsufficientFundsException;
import com.arslan.bank.exception.InvalidAmountException;
import com.arslan.bank.exception.InvalidTransferException;
import com.arslan.bank.exception.ValidationException;
import com.arslan.bank.exception.WithdrawalLimitExceededException;
import com.arslan.bank.interest.FixedRateInterestPolicy;
import com.arslan.bank.interest.InterestPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Account.transferTo davranışı. */
class TransferTest {

    private static final InterestPolicy NO_INTEREST = new FixedRateInterestPolicy(BigDecimal.ZERO);
    private static final LocalDate DAY = LocalDate.of(2026, 12, 8);

    private Customer owner;
    private SavingsAccount savings;
    private CheckingAccount checking;

    @BeforeEach
    void setUp() {
        owner = new Customer("C1", "Ömer Talha Arslan");
        savings = new SavingsAccount("TR-1", owner, NO_INTEREST);
        checking = new CheckingAccount("TR-2", owner, new BigDecimal("500"), NO_INTEREST);
        savings.deposit(new BigDecimal("1000"), DAY);
    }

    @Test
    void transferMovesMoneyBetweenAccounts() {
        savings.transferTo(checking, new BigDecimal("300"), DAY);

        assertEquals(new BigDecimal("700.00"), savings.getBalance());
        assertEquals(new BigDecimal("300.00"), checking.getBalance());
    }

    @Test
    void transferIsRecordedOnBothAccountsWithCounterparty() {
        savings.transferTo(checking, new BigDecimal("300"), DAY);

        Transaction out = savings.getTransactionHistory().get(1);
        Transaction in = checking.getTransactionHistory().get(0);
        assertEquals(TransactionType.TRANSFER_OUT, out.getType());
        assertEquals("TR-2", out.getCounterpartyAccountNumber().orElseThrow());
        assertEquals(TransactionType.TRANSFER_IN, in.getType());
        assertEquals("TR-1", in.getCounterpartyAccountNumber().orElseThrow());
    }

    @Test
    void nonTransferTransactionHasNoCounterparty() {
        assertTrue(savings.getTransactionHistory().get(0).getCounterpartyAccountNumber().isEmpty());
    }

    @Test
    void checkingAccountCanTransferUsingOverdraft() {
        checking.transferTo(savings, new BigDecimal("400"), DAY);

        assertEquals(new BigDecimal("-400.00"), checking.getBalance());
        assertEquals(new BigDecimal("1400.00"), savings.getBalance());
    }

    @Test
    void transferToSameAccountIsRejected() {
        assertThrows(InvalidTransferException.class,
                () -> savings.transferTo(savings, BigDecimal.TEN, DAY));
    }

    @Test
    void transferToMissingTargetIsRejected() {
        assertThrows(ValidationException.class, () -> savings.transferTo(null, BigDecimal.TEN, DAY));
    }

    @Test
    void transferWithInvalidAmountIsRejected() {
        assertThrows(InvalidAmountException.class,
                () -> savings.transferTo(checking, new BigDecimal("-5"), DAY));
    }

    @Test
    void transferBeyondSourceRulesIsRejectedAndChangesNothing() {
        assertThrows(InsufficientFundsException.class,
                () -> savings.transferTo(checking, new BigDecimal("1000.01"), DAY));

        assertEquals(new BigDecimal("1000.00"), savings.getBalance());
        assertEquals(new BigDecimal("0.00"), checking.getBalance());
    }

    @Test
    void transferFromFrozenAccountIsRejected() {
        savings.freeze();

        assertThrows(AccountFrozenException.class,
                () -> savings.transferTo(checking, BigDecimal.TEN, DAY));
    }

    @Test
    void transferToFrozenAccountIsRejectedAndSourceKeepsMoney() {
        checking.freeze();

        assertThrows(AccountFrozenException.class,
                () -> savings.transferTo(checking, BigDecimal.TEN, DAY));
        assertEquals(new BigDecimal("1000.00"), savings.getBalance());
        assertEquals(1, savings.getTransactionHistory().size());
    }

    @Test
    void outgoingTransfersCountTowardsSavingsMonthlyLimit() {
        savings.withdraw(BigDecimal.TEN, DAY);
        savings.transferTo(checking, BigDecimal.TEN, DAY);
        savings.transferTo(checking, BigDecimal.TEN, DAY);

        assertThrows(WithdrawalLimitExceededException.class,
                () -> savings.transferTo(checking, BigDecimal.TEN, DAY));
    }

    @Test
    void incomingTransfersDoNotCountTowardsSavingsMonthlyLimit() {
        checking.deposit(new BigDecimal("100"), DAY);
        for (int i = 0; i < 4; i++) {
            checking.transferTo(savings, BigDecimal.TEN, DAY);
        }

        savings.withdraw(BigDecimal.TEN, DAY);

        assertEquals(new BigDecimal("1030.00"), savings.getBalance());
    }
}
