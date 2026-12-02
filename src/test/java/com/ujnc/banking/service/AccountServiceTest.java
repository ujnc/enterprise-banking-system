package com.ujnc.banking.service;

import com.ujnc.banking.dto.AmountRequest;
import com.ujnc.banking.dto.TransferRequest;
import com.ujnc.banking.exception.InsufficientFundsException;
import com.ujnc.banking.model.Account;
import com.ujnc.banking.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository repository;

    private AccountService service;
    private Account checking;
    private Account savings;

    @BeforeEach
    void setUp() {
        service = new AccountService(repository);
        checking = new Account("UJ0000000001", "Alex Morgan", new BigDecimal("500.00"), "USD");
        savings = new Account("UJ0000000002", "Taylor Morgan", new BigDecimal("100.00"), "USD");
    }

    @Test
    void depositAddsAmountToBalance() {
        when(repository.findByAccountNumber("UJ0000000001")).thenReturn(Optional.of(checking));

        var response = service.deposit("UJ0000000001", new BigDecimal("75.00"));

        assertEquals(new BigDecimal("575.00"), response.balance());
    }

    @Test
    void withdrawSubtractsAmountFromBalance() {
        when(repository.findByAccountNumber("UJ0000000001")).thenReturn(Optional.of(checking));

        var response = service.withdraw("UJ0000000001", new BigDecimal("125.00"));

        assertEquals(new BigDecimal("375.00"), response.balance());
    }

    @Test
    void withdrawRejectsAmountGreaterThanBalance() {
        when(repository.findByAccountNumber("UJ0000000001")).thenReturn(Optional.of(checking));

        assertThrows(InsufficientFundsException.class,
                () -> service.withdraw("UJ0000000001", new BigDecimal("900.00")));
        assertEquals(new BigDecimal("500.00"), checking.getBalance());
    }

    @Test
    void transferMovesMoneyBetweenAccounts() {
        when(repository.findByAccountNumber("UJ0000000001")).thenReturn(Optional.of(checking));
        when(repository.findByAccountNumber("UJ0000000002")).thenReturn(Optional.of(savings));

        service.transfer("UJ0000000001",
                new TransferRequest("UJ0000000002", new BigDecimal("150.00")));

        assertEquals(new BigDecimal("350.00"), checking.getBalance());
        assertEquals(new BigDecimal("250.00"), savings.getBalance());
    }

    @Test
    void transferRejectsInsufficientFunds() {
        when(repository.findByAccountNumber("UJ0000000001")).thenReturn(Optional.of(checking));
        when(repository.findByAccountNumber("UJ0000000002")).thenReturn(Optional.of(savings));

        assertThrows(InsufficientFundsException.class,
                () -> service.transfer("UJ0000000001",
                        new TransferRequest("UJ0000000002", new BigDecimal("800.00"))));

        assertEquals(new BigDecimal("500.00"), checking.getBalance());
        assertEquals(new BigDecimal("100.00"), savings.getBalance());
    }
}
