package com.arslan.bank.exception;

/** Tutar boş, sıfır/negatif ya da kuruştan daha küçük hassasiyette olduğunda fırlatılır. */
public class InvalidAmountException extends ValidationException {

    public InvalidAmountException(String message) {
        super(message);
    }
}
