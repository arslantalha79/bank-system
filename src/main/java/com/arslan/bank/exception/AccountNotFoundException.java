package com.arslan.bank.exception;

/** Verilen numaraya sahip bir hesap bulunamadığında fırlatılır. */
public class AccountNotFoundException extends BankException {

    public AccountNotFoundException(String message) {
        super(message);
    }
}
