package com.arslan.bank.interest;

import com.arslan.bank.exception.ValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Pozitif bakiyeye sabit aylık oranla faiz uygular.
 * Sıfır ya da eksi bakiyeye (ör. ek hesap kullanımı) faiz verilmez.
 */
public final class FixedRateInterestPolicy implements InterestPolicy {

    private static final int MONEY_SCALE = 2;

    private final BigDecimal monthlyRate;

    /** @param monthlyRate aylık oran, ondalık olarak (ör. %1,5 için 0.015) */
    public FixedRateInterestPolicy(BigDecimal monthlyRate) {
        if (monthlyRate == null || monthlyRate.signum() < 0) {
            throw new ValidationException("Aylık faiz oranı negatif ya da boş olamaz");
        }
        this.monthlyRate = monthlyRate;
    }

    @Override
    public BigDecimal calculateMonthlyInterest(BigDecimal balance) {
        if (balance == null) {
            throw new ValidationException("Faiz hesaplanacak bakiye boş olamaz");
        }
        if (balance.signum() <= 0) {
            return BigDecimal.ZERO.setScale(MONEY_SCALE);
        }
        return balance.multiply(monthlyRate).setScale(MONEY_SCALE, RoundingMode.HALF_EVEN);
    }

    public BigDecimal getMonthlyRate() {
        return monthlyRate;
    }
}
