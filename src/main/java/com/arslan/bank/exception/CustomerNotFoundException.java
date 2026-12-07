package com.arslan.bank.exception;

/** Verilen numaraya sahip kayıtlı bir müşteri bulunamadığında fırlatılır. */
public class CustomerNotFoundException extends BankException {

    public CustomerNotFoundException(String message) {
        super(message);
    }
}
