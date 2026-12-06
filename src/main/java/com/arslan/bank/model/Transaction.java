package com.arslan.bank.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Bir hesap hareketinin değişmez kaydı.
 * Yalnızca {@link Account} tarafından, doğrulanmış verilerle oluşturulur;
 * bu yüzden yapıcı metot paket içine kapalıdır.
 */
public final class Transaction {

    private final TransactionType type;
    private final BigDecimal amount;
    private final LocalDate date;
    private final BigDecimal balanceAfter;

    Transaction(TransactionType type, BigDecimal amount, LocalDate date, BigDecimal balanceAfter) {
        this.type = type;
        this.amount = amount;
        this.date = date;
        this.balanceAfter = balanceAfter;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }
}
