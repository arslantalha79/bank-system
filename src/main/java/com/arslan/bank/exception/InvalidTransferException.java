package com.arslan.bank.exception;

/** Transfer kurala aykırı olduğunda (ör. bir hesaptan kendisine) fırlatılır. */
public class InvalidTransferException extends BankException {

    public InvalidTransferException(String message) {
        super(message);
    }
}
