package com.arslan.bank.exception;

/** Aynı ay (ya da daha önceki bir ay) için faiz ikinci kez uygulanmaya çalışıldığında fırlatılır. */
public class InterestAlreadyAppliedException extends BankException {

    public InterestAlreadyAppliedException(String message) {
        super(message);
    }
}
