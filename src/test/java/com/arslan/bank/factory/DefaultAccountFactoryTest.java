package com.arslan.bank.factory;

import com.arslan.bank.exception.ValidationException;
import com.arslan.bank.model.Account;
import com.arslan.bank.model.CheckingAccount;
import com.arslan.bank.model.Customer;
import com.arslan.bank.model.SavingsAccount;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DefaultAccountFactoryTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);

    private final DefaultAccountFactory factory = new DefaultAccountFactory();
    private final Customer owner = new Customer("C1", "Ömer Talha Arslan");

    @Test
    void createsCheckingAccountWithDefaultOverdraftLimit() {
        Account account = factory.create(AccountType.CHECKING, "TR-1", owner);

        CheckingAccount checking = assertInstanceOf(CheckingAccount.class, account);
        assertEquals(DefaultAccountFactory.CHECKING_OVERDRAFT_LIMIT, checking.getOverdraftLimit());
    }

    @Test
    void createsSavingsAccount() {
        assertInstanceOf(SavingsAccount.class, factory.create(AccountType.SAVINGS, "TR-2", owner));
    }

    @Test
    void checkingAccountEarnsCheckingRate() {
        Account account = factory.create(AccountType.CHECKING, "TR-1", owner);
        account.deposit(new BigDecimal("1000"), DAY);

        assertEquals(new BigDecimal("1.00"), account.applyMonthlyInterest(DAY));
    }

    @Test
    void savingsAccountEarnsSavingsRate() {
        Account account = factory.create(AccountType.SAVINGS, "TR-2", owner);
        account.deposit(new BigDecimal("1000"), DAY);

        assertEquals(new BigDecimal("15.00"), account.applyMonthlyInterest(DAY));
    }

    @Test
    void missingTypeIsRejected() {
        assertThrows(ValidationException.class, () -> factory.create(null, "TR-3", owner));
    }
}
