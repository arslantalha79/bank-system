package com.arslan.bank.model;

import com.arslan.bank.exception.ValidationException;

/** Banka müşterisi. Değişmezdir (immutable). */
public final class Customer {

    private final String id;
    private final String fullName;

    public Customer(String id, String fullName) {
        this.id = requireText(id, "Müşteri numarası boş olamaz");
        this.fullName = requireText(fullName, "Müşteri adı boş olamaz");
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(message);
        }
        return value.trim();
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }
}
