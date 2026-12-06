package com.arslan.bank.interest;

import com.arslan.bank.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FixedRateInterestPolicyTest {

    private final FixedRateInterestPolicy policy = new FixedRateInterestPolicy(new BigDecimal("0.015"));

    @Test
    void calculatesInterestOnPositiveBalance() {
        assertEquals(new BigDecimal("15.00"), policy.calculateMonthlyInterest(new BigDecimal("1000")));
    }

    @Test
    void roundsInterestToTwoDecimals() {
        // 33.30 * 0.015 = 0.4995 -> 0.50
        assertEquals(new BigDecimal("0.50"), policy.calculateMonthlyInterest(new BigDecimal("33.30")));
    }

    @Test
    void zeroBalanceEarnsNoInterest() {
        assertEquals(new BigDecimal("0.00"), policy.calculateMonthlyInterest(BigDecimal.ZERO));
    }

    @Test
    void negativeBalanceEarnsNoInterest() {
        assertEquals(new BigDecimal("0.00"), policy.calculateMonthlyInterest(new BigDecimal("-500")));
    }

    @Test
    void zeroRateIsAllowedAndProducesNoInterest() {
        FixedRateInterestPolicy noInterest = new FixedRateInterestPolicy(BigDecimal.ZERO);

        assertEquals(new BigDecimal("0.00"), noInterest.calculateMonthlyInterest(new BigDecimal("1000")));
    }

    @Test
    void nullBalanceIsRejected() {
        assertThrows(ValidationException.class, () -> policy.calculateMonthlyInterest(null));
    }

    @Test
    void negativeRateIsRejected() {
        assertThrows(ValidationException.class, () -> new FixedRateInterestPolicy(new BigDecimal("-0.01")));
    }

    @Test
    void nullRateIsRejected() {
        assertThrows(ValidationException.class, () -> new FixedRateInterestPolicy(null));
    }
}
