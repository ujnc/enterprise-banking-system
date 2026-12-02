package com.ujnc.banking.service;

import com.ujnc.banking.dto.*;
import com.ujnc.banking.exception.InsufficientFundsException;
import com.ujnc.banking.exception.ResourceNotFoundException;
import com.ujnc.banking.model.Account;
import com.ujnc.banking.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class AccountService {
    private final AccountRepository repository;

    public AccountService(AccountRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public AccountResponse create(CreateAccountRequest request) {
        String accountNumber;
        do {
            accountNumber = "UJ" + UUID.randomUUID().toString().replace("-", "")
                    .substring(0, 10).toUpperCase();
        } while (repository.existsByAccountNumber(accountNumber));

        Account account = new Account(accountNumber, request.customerName(),
                request.openingBalance().setScale(2), request.currency());
        return AccountResponse.from(repository.save(account));
    }

    @Transactional(readOnly = true)
    public AccountResponse getByAccountNumber(String accountNumber) {
        return AccountResponse.from(findAccount(accountNumber));
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAll() {
        return repository.findAll().stream().map(AccountResponse::from).toList();
    }

    @Transactional
    public AccountResponse deposit(String accountNumber, BigDecimal amount) {
        Account account = findAccount(accountNumber);
        account.setBalance(account.getBalance().add(amount).setScale(2));
        return AccountResponse.from(account);
    }

    @Transactional
    public AccountResponse withdraw(String accountNumber, BigDecimal amount) {
        Account account = findAccount(accountNumber);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds for this withdrawal");
        }
        account.setBalance(account.getBalance().subtract(amount).setScale(2));
        return AccountResponse.from(account);
    }

    @Transactional
    public AccountResponse transfer(String sourceNumber, TransferRequest request) {
        Account source = findAccount(sourceNumber);
        Account destination = findAccount(request.destinationAccountNumber());
        if (source.getAccountNumber().equals(destination.getAccountNumber())) {
            throw new IllegalArgumentException("Source and destination accounts must be different");
        }
        if (!source.getCurrency().equals(destination.getCurrency())) {
            throw new IllegalArgumentException("Both accounts must use the same currency");
        }
        if (source.getBalance().compareTo(request.amount()) < 0) {
            throw new InsufficientFundsException("Insufficient funds for this transfer");
        }
        source.setBalance(source.getBalance().subtract(request.amount()).setScale(2));
        destination.setBalance(destination.getBalance().add(request.amount()).setScale(2));
        return AccountResponse.from(source);
    }

    private Account findAccount(String accountNumber) {
        return repository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account not found: " + accountNumber));
    }
}
