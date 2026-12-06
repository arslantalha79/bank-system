package com.arslan.bank.model;

import com.arslan.bank.exception.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomerTest {

    @Test
    void createsCustomerWithTrimmedName() {
        Customer customer = new Customer("C1", "  Ömer Talha Arslan ");

        assertEquals("Ömer Talha Arslan", customer.getFullName());
    }

    @Test
    void rejectsBlankName() {
        assertThrows(ValidationException.class, () -> new Customer("C1", "   "));
    }

    @Test
    void rejectsNullId() {
        assertThrows(ValidationException.class, () -> new Customer(null, "Ömer"));
    }
}
