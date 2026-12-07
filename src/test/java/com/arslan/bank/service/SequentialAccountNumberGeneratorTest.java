package com.arslan.bank.service;

import com.arslan.bank.exception.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SequentialAccountNumberGeneratorTest {

    @Test
    void generatesIncreasingNumbersWithPrefix() {
        SequentialAccountNumberGenerator generator = new SequentialAccountNumberGenerator("TR");

        assertEquals("TR-000001", generator.next());
        assertEquals("TR-000002", generator.next());
    }

    @Test
    void blankPrefixIsRejected() {
        assertThrows(ValidationException.class, () -> new SequentialAccountNumberGenerator(" "));
    }
}
