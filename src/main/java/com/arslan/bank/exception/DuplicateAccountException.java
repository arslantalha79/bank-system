package com.arslan.bank.exception;

/** Aynı hesap numarasına sahip ikinci bir hesap kaydedilmeye çalışıldığında fırlatılır. */
public class DuplicateAccountException extends BankException {

    public DuplicateAccountException(String message) {
        super(message);
    }
}
