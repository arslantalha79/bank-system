package com.arslan.bank.exception;

/** Hesapta, kurallar dahilinde çekilebilecek yeterli bakiye olmadığında fırlatılır. */
public class InsufficientFundsException extends BankException {

    public InsufficientFundsException(String message) {
        super(message);
    }
}
