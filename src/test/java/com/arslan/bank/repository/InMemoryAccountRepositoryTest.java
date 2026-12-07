package com.arslan.bank.repository;

import com.arslan.bank.exception.DuplicateAccountException;
import com.arslan.bank.exception.ValidationException;
import com.arslan.bank.interest.FixedRateInterestPolicy;
import com.arslan.bank.model.Account;
import com.arslan.bank.model.Customer;
import com.arslan.bank.model.SavingsAccount;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryAccountRepositoryTest {

    private final InMemoryAccountRepository repository = new InMemoryAccountRepository();
    private final Customer owner = new Customer("C1", "Ömer Talha Arslan");

    private Account savings(String number) {
        return new SavingsAccount(number, owner, new FixedRateInterestPolicy(BigDecimal.ZERO));
    }

    @Test
    void savedAccountCanBeFoundByNumber() {
        Account account = savings("TR-1");
        repository.save(account);

        assertSame(account, repository.findByNumber("TR-1").orElseThrow());
    }

    @Test
    void unknownNumberReturnsEmptyOptional() {
        assertTrue(repository.findByNumber("YOK").isEmpty());
    }

    @Test
    void savingSameNumberTwiceIsRejected() {
        repository.save(savings("TR-1"));

        assertThrows(DuplicateAccountException.class, () -> repository.save(savings("TR-1")));
    }

    @Test
    void savingNullIsRejected() {
        assertThrows(ValidationException.class, () -> repository.save(null));
    }

    @Test
    void findAllKeepsInsertionOrder() {
        repository.save(savings("TR-2"));
        repository.save(savings("TR-1"));

        assertEquals("TR-2", repository.findAll().get(0).getAccountNumber());
        assertEquals("TR-1", repository.findAll().get(1).getAccountNumber());
    }

    @Test
    void findAllCannotBeModifiedFromOutside() {
        assertThrows(UnsupportedOperationException.class, () -> repository.findAll().add(savings("TR-9")));
    }
}
