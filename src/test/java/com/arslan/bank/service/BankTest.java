package com.arslan.bank.service;

import com.arslan.bank.exception.AccountFrozenException;
import com.arslan.bank.exception.AccountNotFoundException;
import com.arslan.bank.exception.CustomerNotFoundException;
import com.arslan.bank.exception.DuplicateCustomerException;
import com.arslan.bank.exception.InsufficientFundsException;
import com.arslan.bank.exception.InterestAlreadyAppliedException;
import com.arslan.bank.exception.InvalidTransferException;
import com.arslan.bank.exception.ValidationException;
import com.arslan.bank.factory.AccountType;
import com.arslan.bank.factory.DefaultAccountFactory;
import com.arslan.bank.model.Account;
import com.arslan.bank.model.AccountStatus;
import com.arslan.bank.model.CheckingAccount;
import com.arslan.bank.model.SavingsAccount;
import com.arslan.bank.model.Transaction;
import com.arslan.bank.model.TransactionType;
import com.arslan.bank.repository.InMemoryAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BankTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);

    private Bank bank;

    @BeforeEach
    void setUp() {
        bank = new Bank(new InMemoryAccountRepository(), new DefaultAccountFactory(),
                new SequentialAccountNumberGenerator("TR"));
        bank.registerCustomer("C1", "Ömer Talha Arslan");
    }

    // --- kurulum ---

    @Test
    void missingDependencyIsRejected() {
        assertThrows(ValidationException.class,
                () -> new Bank(null, new DefaultAccountFactory(), new SequentialAccountNumberGenerator("TR")));
    }

    // --- müşteri ---

    @Test
    void registeredCustomerCanBeFound() {
        assertEquals("Ömer Talha Arslan", bank.findCustomer("C1").getFullName());
    }

    @Test
    void registeringSameCustomerIdTwiceIsRejected() {
        assertThrows(DuplicateCustomerException.class, () -> bank.registerCustomer("C1", "Başka Biri"));
    }

    @Test
    void findingUnknownCustomerIsRejected() {
        assertThrows(CustomerNotFoundException.class, () -> bank.findCustomer("C99"));
    }

    // --- hesap açma ---

    @Test
    void openAccountCreatesAccountOfRequestedType() {
        Account account = bank.openAccount("C1", AccountType.SAVINGS);

        assertInstanceOf(SavingsAccount.class, account);
        assertEquals("TR-000001", account.getAccountNumber());
    }

    @Test
    void openedAccountCanBeFoundByNumber() {
        Account account = bank.openAccount("C1", AccountType.CHECKING);

        assertSame(account, bank.findAccount(account.getAccountNumber()));
    }

    @Test
    void openingAccountForUnknownCustomerIsRejected() {
        assertThrows(CustomerNotFoundException.class, () -> bank.openAccount("C99", AccountType.CHECKING));
    }

    @Test
    void openingAccountWithoutTypeIsRejected() {
        assertThrows(ValidationException.class, () -> bank.openAccount("C1", null));
    }

    @Test
    void findingUnknownAccountIsRejected() {
        assertThrows(AccountNotFoundException.class, () -> bank.findAccount("TR-999999"));
    }

    @Test
    void getAccountsOfReturnsOnlyThatCustomersAccounts() {
        bank.registerCustomer("C2", "Diğer Müşteri");
        Account mine = bank.openAccount("C1", AccountType.CHECKING);
        bank.openAccount("C2", AccountType.SAVINGS);

        assertEquals(List.of(mine), bank.getAccountsOf("C1"));
    }

    @Test
    void getAccountsOfUnknownCustomerIsRejected() {
        assertThrows(CustomerNotFoundException.class, () -> bank.getAccountsOf("C99"));
    }

    // --- para hareketleri ---

    @Test
    void depositThroughBankIncreasesBalance() {
        String number = bank.openAccount("C1", AccountType.SAVINGS).getAccountNumber();

        bank.deposit(number, new BigDecimal("500"), DAY);

        assertEquals(new BigDecimal("500.00"), bank.findAccount(number).getBalance());
    }

    @Test
    void depositToUnknownAccountIsRejected() {
        assertThrows(AccountNotFoundException.class,
                () -> bank.deposit("TR-999999", BigDecimal.TEN, DAY));
    }

    @Test
    void withdrawThroughBankDecreasesBalance() {
        String number = bank.openAccount("C1", AccountType.SAVINGS).getAccountNumber();
        bank.deposit(number, new BigDecimal("500"), DAY);

        bank.withdraw(number, new BigDecimal("200"), DAY);

        assertEquals(new BigDecimal("300.00"), bank.findAccount(number).getBalance());
    }

    @Test
    void withdrawThroughBankAppliesAccountRules() {
        String number = bank.openAccount("C1", AccountType.SAVINGS).getAccountNumber();

        assertThrows(InsufficientFundsException.class, () -> bank.withdraw(number, BigDecimal.TEN, DAY));
    }

    @Test
    void withdrawFromUnknownAccountIsRejected() {
        assertThrows(AccountNotFoundException.class,
                () -> bank.withdraw("TR-999999", BigDecimal.TEN, DAY));
    }

    // --- transfer ---

    @Test
    void transferThroughBankMovesMoney() {
        String from = bank.openAccount("C1", AccountType.SAVINGS).getAccountNumber();
        String to = bank.openAccount("C1", AccountType.CHECKING).getAccountNumber();
        bank.deposit(from, new BigDecimal("500"), DAY);

        bank.transfer(from, to, new BigDecimal("200"), DAY);

        assertEquals(new BigDecimal("300.00"), bank.findAccount(from).getBalance());
        assertEquals(new BigDecimal("200.00"), bank.findAccount(to).getBalance());
    }

    @Test
    void transferBetweenDifferentCustomersIsAllowed() {
        bank.registerCustomer("C2", "Diğer Müşteri");
        String from = bank.openAccount("C1", AccountType.CHECKING).getAccountNumber();
        String to = bank.openAccount("C2", AccountType.SAVINGS).getAccountNumber();

        bank.transfer(from, to, new BigDecimal("100"), DAY);

        assertEquals(new BigDecimal("100.00"), bank.findAccount(to).getBalance());
    }

    @Test
    void transferFromUnknownAccountIsRejected() {
        String to = bank.openAccount("C1", AccountType.CHECKING).getAccountNumber();

        assertThrows(AccountNotFoundException.class,
                () -> bank.transfer("TR-999999", to, BigDecimal.TEN, DAY));
    }

    @Test
    void transferToUnknownAccountIsRejectedAndSourceKeepsMoney() {
        String from = bank.openAccount("C1", AccountType.SAVINGS).getAccountNumber();
        bank.deposit(from, new BigDecimal("500"), DAY);

        assertThrows(AccountNotFoundException.class,
                () -> bank.transfer(from, "TR-999999", BigDecimal.TEN, DAY));
        assertEquals(new BigDecimal("500.00"), bank.findAccount(from).getBalance());
    }

    @Test
    void transferToSameAccountThroughBankIsRejected() {
        String number = bank.openAccount("C1", AccountType.CHECKING).getAccountNumber();

        assertThrows(InvalidTransferException.class,
                () -> bank.transfer(number, number, BigDecimal.TEN, DAY));
    }

    // --- işlem geçmişi ---

    @Test
    void transactionHistoryShowsBankOperations() {
        String number = bank.openAccount("C1", AccountType.CHECKING).getAccountNumber();
        bank.deposit(number, new BigDecimal("100"), DAY);

        List<Transaction> history = bank.getTransactionHistory(number);

        assertEquals(1, history.size());
        assertEquals(TransactionType.DEPOSIT, history.get(0).getType());
    }

    @Test
    void transactionHistoryOfUnknownAccountIsRejected() {
        assertThrows(AccountNotFoundException.class, () -> bank.getTransactionHistory("TR-999999"));
    }

    // --- dondurma ---

    @Test
    void freezeAccountFreezesIt() {
        String number = bank.openAccount("C1", AccountType.CHECKING).getAccountNumber();

        bank.freezeAccount(number);

        assertEquals(AccountStatus.FROZEN, bank.findAccount(number).getStatus());
    }

    @Test
    void frozenAccountRejectsDepositThroughBank() {
        String number = bank.openAccount("C1", AccountType.CHECKING).getAccountNumber();
        bank.freezeAccount(number);

        assertThrows(AccountFrozenException.class, () -> bank.deposit(number, BigDecimal.TEN, DAY));
    }

    @Test
    void freezingUnknownAccountIsRejected() {
        assertThrows(AccountNotFoundException.class, () -> bank.freezeAccount("TR-999999"));
    }

    // --- aylık faiz ---

    @Test
    void monthlyInterestUsesDifferentRatesPerAccountType() {
        String checking = bank.openAccount("C1", AccountType.CHECKING).getAccountNumber();
        String savings = bank.openAccount("C1", AccountType.SAVINGS).getAccountNumber();
        bank.deposit(checking, new BigDecimal("1000"), DAY);
        bank.deposit(savings, new BigDecimal("1000"), DAY);

        BigDecimal total = bank.applyMonthlyInterest(DAY);

        assertEquals(new BigDecimal("16.00"), total);
        assertEquals(new BigDecimal("1001.00"), bank.findAccount(checking).getBalance());
        assertEquals(new BigDecimal("1015.00"), bank.findAccount(savings).getBalance());
    }

    @Test
    void monthlyInterestSkipsFrozenAccounts() {
        String number = bank.openAccount("C1", AccountType.SAVINGS).getAccountNumber();
        bank.deposit(number, new BigDecimal("1000"), DAY);
        bank.freezeAccount(number);

        BigDecimal total = bank.applyMonthlyInterest(DAY);

        assertEquals(new BigDecimal("0.00"), total);
        assertEquals(new BigDecimal("1000.00"), bank.findAccount(number).getBalance());
    }

    @Test
    void applyingMonthlyInterestTwiceInSameMonthIsRejected() {
        String number = bank.openAccount("C1", AccountType.SAVINGS).getAccountNumber();
        bank.deposit(number, new BigDecimal("1000"), DAY);
        bank.applyMonthlyInterest(DAY);

        assertThrows(InterestAlreadyAppliedException.class, () -> bank.applyMonthlyInterest(DAY.plusDays(5)));
    }

    @Test
    void rejectedMonthlyInterestChangesNoAccount() {
        String first = bank.openAccount("C1", AccountType.SAVINGS).getAccountNumber();
        bank.deposit(first, new BigDecimal("1000"), DAY);
        bank.applyMonthlyInterest(DAY);
        String second = bank.openAccount("C1", AccountType.SAVINGS).getAccountNumber();
        bank.deposit(second, new BigDecimal("1000"), DAY);

        assertThrows(InterestAlreadyAppliedException.class, () -> bank.applyMonthlyInterest(DAY));
        assertEquals(new BigDecimal("1000.00"), bank.findAccount(second).getBalance());
    }

    @Test
    void applyingMonthlyInterestWithoutDateIsRejected() {
        assertThrows(ValidationException.class, () -> bank.applyMonthlyInterest(null));
    }

    @Test
    void openedCheckingAccountGetsOverdraftFromFactory() {
        Account account = bank.openAccount("C1", AccountType.CHECKING);

        assertTrue(((CheckingAccount) account).getOverdraftLimit().signum() > 0);
    }
}
