package com.arslan.bank.exception;

/** Tasarruf hesabında aylık çekim sayısı sınırı aşıldığında fırlatılır. */
public class WithdrawalLimitExceededException extends BankException {

    public WithdrawalLimitExceededException(String message) {
        super(message);
    }
}
