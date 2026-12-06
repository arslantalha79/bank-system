package com.arslan.bank.exception;

/** Dondurulmuş bir hesap üzerinde işlem yapılmaya çalışıldığında fırlatılır. */
public class AccountFrozenException extends BankException {

    public AccountFrozenException(String message) {
        super(message);
    }
}
