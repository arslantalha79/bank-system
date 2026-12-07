package com.arslan.bank.exception;

/** Aynı müşteri numarasıyla ikinci kez kayıt yapılmaya çalışıldığında fırlatılır. */
public class DuplicateCustomerException extends BankException {

    public DuplicateCustomerException(String message) {
        super(message);
    }
}
