package com.arslan.bank.interest;

import java.math.BigDecimal;

/**
 * <b>Strategy:</b> bir hesabın aylık faizinin nasıl hesaplanacağını tanımlar.
 * Hesaplar bu arayüze bağımlıdır, somut hesaplama yöntemine değil (Dependency Inversion);
 * yeni bir faiz modeli eklemek mevcut hesap sınıflarını değiştirmeyi gerektirmez (Open/Closed).
 */
public interface InterestPolicy {

    /**
     * Verilen bakiye için bir aylık faiz tutarını hesaplar.
     * Sonuç hiçbir zaman negatif değildir; faiz yoksa sıfır döner.
     */
    BigDecimal calculateMonthlyInterest(BigDecimal balance);
}
