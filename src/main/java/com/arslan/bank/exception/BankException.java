package com.arslan.bank.exception;

/**
 * Bankacılık alanındaki tüm iş kuralı ihlallerinin temel sınıfı.
 * <p>
 * Unchecked (RuntimeException) seçildi: bu hatalar çağıranın programlama
 * ya da iş kuralı ihlalinden doğar ve her çağrı noktasında try/catch
 * zorunluluğu getirmek API'yi gereksiz yere kirletir. Testler yine de
 * hangi exception'ın fırlatıldığını açıkça doğrular.
 */
public class BankException extends RuntimeException {

    public BankException(String message) {
        super(message);
    }
}
