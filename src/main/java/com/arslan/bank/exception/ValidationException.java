package com.arslan.bank.exception;

/** Bir metoda geçersiz veri (boş isim, boş tarih vb.) verildiğinde fırlatılır. */
public class ValidationException extends BankException {

    public ValidationException(String message) {
        super(message);
    }
}
