package com.arslan.bank.model;

import com.arslan.bank.exception.AccountFrozenException;
import com.arslan.bank.exception.InterestAlreadyAppliedException;
import com.arslan.bank.exception.InvalidAmountException;
import com.arslan.bank.exception.ValidationException;
import com.arslan.bank.interest.InterestPolicy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * Tüm hesap türlerinin ortak davranışı.
 * <p>
 * <b>Template Method:</b> {@link #withdraw(BigDecimal, LocalDate)} çekim akışını
 * (durum kontrolü → tutar doğrulama → türe özgü kural → bakiye güncelleme → kayıt)
 * sabitler; alt sınıflar yalnızca {@link #checkWithdrawalRules(BigDecimal, LocalDate)}
 * adımını kendi kurallarıyla doldurur. Böylece yeni bir hesap türü eklemek mevcut
 * kodu değiştirmeyi gerektirmez (Open/Closed).
 * <p>
 * <b>Strategy:</b> aylık faiz hesabı dışarıdan verilen {@link InterestPolicy}'ye
 * devredilir; hesap, faizin nasıl hesaplandığını bilmez.
 */
public abstract class Account {

    private static final int MONEY_SCALE = 2;

    private final String accountNumber;
    private final Customer owner;
    private final InterestPolicy interestPolicy;
    private final List<Transaction> transactions = new ArrayList<>();
    private BigDecimal balance = BigDecimal.ZERO.setScale(MONEY_SCALE);
    private AccountStatus status = AccountStatus.ACTIVE;
    private YearMonth lastInterestMonth;

    protected Account(String accountNumber, Customer owner, InterestPolicy interestPolicy) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new ValidationException("Hesap numarası boş olamaz");
        }
        if (owner == null) {
            throw new ValidationException("Hesap sahibi boş olamaz");
        }
        if (interestPolicy == null) {
            throw new ValidationException("Faiz politikası boş olamaz");
        }
        this.accountNumber = accountNumber.trim();
        this.owner = owner;
        this.interestPolicy = interestPolicy;
    }

    /** Hesaba para yatırır. */
    public final void deposit(BigDecimal amount, LocalDate date) {
        ensureActive();
        BigDecimal validAmount = validateAmount(amount);
        LocalDate validDate = requireDate(date);
        balance = balance.add(validAmount);
        record(TransactionType.DEPOSIT, validAmount, validDate);
    }

    /** Hesaptan para çeker. Akış sabittir, türe özgü kurallar alt sınıftadır. */
    public final void withdraw(BigDecimal amount, LocalDate date) {
        ensureActive();
        BigDecimal validAmount = validateAmount(amount);
        LocalDate validDate = requireDate(date);
        checkWithdrawalRules(validAmount, validDate);
        balance = balance.subtract(validAmount);
        record(TransactionType.WITHDRAWAL, validAmount, validDate);
    }

    /**
     * Verilen tarihin ayı için aylık faizi uygular ve uygulanan faiz tutarını döndürür.
     * Her ay için en fazla bir kez uygulanabilir; ayların sırası geriye gidemez.
     * Faiz sıfır çıkarsa bakiye değişmez ve işlem kaydı oluşturulmaz.
     */
    public final BigDecimal applyMonthlyInterest(LocalDate date) {
        ensureActive();
        YearMonth month = YearMonth.from(requireDate(date));
        if (!isInterestDue(date)) {
            throw new InterestAlreadyAppliedException(
                    "Faiz en son " + lastInterestMonth + " için uygulandı; " + month + " için uygulanamaz");
        }
        BigDecimal interest = interestPolicy.calculateMonthlyInterest(balance)
                .setScale(MONEY_SCALE, RoundingMode.HALF_EVEN);
        lastInterestMonth = month;
        if (interest.signum() > 0) {
            balance = balance.add(interest);
            record(TransactionType.INTEREST, interest, date);
        }
        return interest;
    }

    /** Verilen tarihin ayı için henüz faiz uygulanmadıysa {@code true} döner. */
    public final boolean isInterestDue(LocalDate date) {
        YearMonth month = YearMonth.from(requireDate(date));
        return lastInterestMonth == null || month.isAfter(lastInterestMonth);
    }

    /** Hesabı dondurur; dondurulmuş hesapta para hareketi yapılamaz. */
    public final void freeze() {
        if (status == AccountStatus.FROZEN) {
            throw new AccountFrozenException("Hesap zaten dondurulmuş: " + accountNumber);
        }
        status = AccountStatus.FROZEN;
    }

    /** İşlem geçmişinin değiştirilemez bir kopyasını, gerçekleşme sırasıyla döndürür. */
    public final List<Transaction> getTransactionHistory() {
        return List.copyOf(transactions);
    }

    /**
     * Türe özgü çekim kuralı. Kural ihlal edilirse uygun bir
     * {@link com.arslan.bank.exception.BankException} fırlatılmalıdır.
     */
    protected abstract void checkWithdrawalRules(BigDecimal amount, LocalDate date);

    /** Verilen ay içinde yapılmış çekim sayısı. */
    protected final long countWithdrawalsInMonth(LocalDate date) {
        YearMonth month = YearMonth.from(date);
        return transactions.stream()
                .filter(t -> t.getType() == TransactionType.WITHDRAWAL)
                .filter(t -> YearMonth.from(t.getDate()).equals(month))
                .count();
    }

    private void ensureActive() {
        if (status == AccountStatus.FROZEN) {
            throw new AccountFrozenException("Dondurulmuş hesapta işlem yapılamaz: " + accountNumber);
        }
    }

    private static BigDecimal validateAmount(BigDecimal amount) {
        if (amount == null) {
            throw new InvalidAmountException("Tutar boş olamaz");
        }
        if (amount.signum() <= 0) {
            throw new InvalidAmountException("Tutar sıfırdan büyük olmalı: " + amount);
        }
        if (amount.stripTrailingZeros().scale() > MONEY_SCALE) {
            throw new InvalidAmountException("Tutar en fazla iki ondalık basamak içerebilir: " + amount);
        }
        return amount.setScale(MONEY_SCALE);
    }

    private static LocalDate requireDate(LocalDate date) {
        if (date == null) {
            throw new ValidationException("İşlem tarihi boş olamaz");
        }
        return date;
    }

    private void record(TransactionType type, BigDecimal amount, LocalDate date) {
        transactions.add(new Transaction(type, amount, date, balance));
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public Customer getOwner() {
        return owner;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public AccountStatus getStatus() {
        return status;
    }
}
