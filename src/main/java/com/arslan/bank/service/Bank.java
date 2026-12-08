package com.arslan.bank.service;

import com.arslan.bank.exception.AccountNotFoundException;
import com.arslan.bank.exception.CustomerNotFoundException;
import com.arslan.bank.exception.DuplicateCustomerException;
import com.arslan.bank.exception.InterestAlreadyAppliedException;
import com.arslan.bank.exception.ValidationException;
import com.arslan.bank.factory.AccountFactory;
import com.arslan.bank.factory.AccountType;
import com.arslan.bank.model.Account;
import com.arslan.bank.model.AccountStatus;
import com.arslan.bank.model.Customer;
import com.arslan.bank.model.Transaction;
import com.arslan.bank.repository.AccountRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * <b>Facade:</b> bankanın dışarıya açılan tek giriş noktası. Müşteri ve hesap
 * işlemlerini (transfer dahil) hesap numarası üzerinden yürütür; hesap üretimini
 * {@link AccountFactory}'ye, saklamayı {@link AccountRepository}'ye,
 * numara üretimini {@link AccountNumberGenerator}'a devreder.
 * Bağımlılıklar yapıcı metottan verilir (Dependency Injection), bu yüzden test edilebilir.
 */
public class Bank {

    private final AccountRepository accounts;
    private final AccountFactory accountFactory;
    private final AccountNumberGenerator numberGenerator;
    private final Map<String, Customer> customers = new LinkedHashMap<>();

    public Bank(AccountRepository accounts, AccountFactory accountFactory, AccountNumberGenerator numberGenerator) {
        if (accounts == null || accountFactory == null || numberGenerator == null) {
            throw new ValidationException("Banka bağımlılıkları boş olamaz");
        }
        this.accounts = accounts;
        this.accountFactory = accountFactory;
        this.numberGenerator = numberGenerator;
    }

    /** Yeni müşteri kaydeder. */
    public Customer registerCustomer(String customerId, String fullName) {
        Customer customer = new Customer(customerId, fullName);
        if (customers.containsKey(customer.getId())) {
            throw new DuplicateCustomerException("Bu numarayla kayıtlı bir müşteri zaten var: " + customer.getId());
        }
        customers.put(customer.getId(), customer);
        return customer;
    }

    public Customer findCustomer(String customerId) {
        Customer customer = customers.get(customerId);
        if (customer == null) {
            throw new CustomerNotFoundException("Müşteri bulunamadı: " + customerId);
        }
        return customer;
    }

    /** Kayıtlı bir müşteri için verilen türde yeni hesap açar. */
    public Account openAccount(String customerId, AccountType type) {
        Customer owner = findCustomer(customerId);
        Account account = accountFactory.create(type, numberGenerator.next(), owner);
        accounts.save(account);
        return account;
    }

    public Account findAccount(String accountNumber) {
        return accounts.findByNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Hesap bulunamadı: " + accountNumber));
    }

    /** Müşterinin tüm hesapları, açılış sırasıyla. */
    public List<Account> getAccountsOf(String customerId) {
        Customer owner = findCustomer(customerId);
        return accounts.findAll().stream()
                .filter(account -> account.getOwner().equals(owner))
                .toList();
    }

    public void deposit(String accountNumber, BigDecimal amount, LocalDate date) {
        findAccount(accountNumber).deposit(amount, date);
    }

    public void withdraw(String accountNumber, BigDecimal amount, LocalDate date) {
        findAccount(accountNumber).withdraw(amount, date);
    }

    /** İki hesap arasında para aktarır; kurallar kaynak hesabın türüne göre uygulanır. */
    public void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount, LocalDate date) {
        Account from = findAccount(fromAccountNumber);
        Account to = findAccount(toAccountNumber);
        from.transferTo(to, amount, date);
    }

    public List<Transaction> getTransactionHistory(String accountNumber) {
        return findAccount(accountNumber).getTransactionHistory();
    }

    public void freezeAccount(String accountNumber) {
        findAccount(accountNumber).freeze();
    }

    /**
     * Tüm aktif hesaplara verilen ayın faizini uygular ve toplam faizi döndürür.
     * Dondurulmuş hesaplar atlanır. Aktif hesaplardan biri için bu ayın faizi zaten
     * uygulanmışsa hiçbir hesaba dokunulmadan exception fırlatılır (ya hepsi ya hiçbiri).
     */
    public BigDecimal applyMonthlyInterest(LocalDate date) {
        if (date == null) {
            throw new ValidationException("İşlem tarihi boş olamaz");
        }
        List<Account> active = accounts.findAll().stream()
                .filter(account -> account.getStatus() == AccountStatus.ACTIVE)
                .toList();
        for (Account account : active) {
            if (!account.isInterestDue(date)) {
                throw new InterestAlreadyAppliedException(
                        "Bu ayın faizi zaten uygulanmış: " + account.getAccountNumber());
            }
        }
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (Account account : active) {
            total = total.add(account.applyMonthlyInterest(date));
        }
        return total;
    }
}
