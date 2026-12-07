package com.arslan.bank.service;

import com.arslan.bank.exception.ValidationException;

/** Önek + altı haneli sıra numarası üretir: TR-000001, TR-000002, ... */
public final class SequentialAccountNumberGenerator implements AccountNumberGenerator {

    private final String prefix;
    private long counter;

    public SequentialAccountNumberGenerator(String prefix) {
        if (prefix == null || prefix.isBlank()) {
            throw new ValidationException("Hesap numarası öneki boş olamaz");
        }
        this.prefix = prefix.trim();
    }

    @Override
    public String next() {
        counter++;
        return String.format("%s-%06d", prefix, counter);
    }
}
