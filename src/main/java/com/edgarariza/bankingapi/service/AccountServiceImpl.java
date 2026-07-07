package com.edgarariza.bankingapi.service;

import com.edgarariza.bankingapi.dto.*;
import com.edgarariza.bankingapi.exception.AccountNotFoundException;
import com.edgarariza.bankingapi.exception.DuplicateIbanException;
import com.edgarariza.bankingapi.exception.InsufficientFundsException;
import com.edgarariza.bankingapi.model.Account;
import com.edgarariza.bankingapi.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;

    @Override
    @Transactional
    public AccountResponseDTO createAccount(AccountRequestDTO request) {
        if (accountRepository.existsByIban(request.getIban())) {
            throw new DuplicateIbanException(request.getIban());
        }

        Account account = Account.builder()
                .ownerName(request.getOwnerName())
                .iban(request.getIban())
                .balance(request.getInitialBalance())
                .accountType(request.getAccountType())
                .build();

        Account saved = accountRepository.save(account);
        return toResponseDTO(saved);
    }

    @Override
    public List<AccountResponseDTO> getAllAccounts() {
        return accountRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Override
    public AccountResponseDTO getAccountById(Long id) {
        return toResponseDTO(findAccountOrThrow(id));
    }

    @Override
    @Transactional
    public AccountResponseDTO updateAccount(Long id, AccountUpdateDTO request) {
        Account account = findAccountOrThrow(id);
        account.setOwnerName(request.getOwnerName());
        return toResponseDTO(accountRepository.save(account));
    }

    @Override
    @Transactional
    public void deleteAccount(Long id) {
        Account account = findAccountOrThrow(id);
        accountRepository.delete(account);
    }

    @Override
    @Transactional
    public AccountResponseDTO deposit(Long id, BigDecimal amount) {
        Account account = findAccountOrThrow(id);
        account.setBalance(account.getBalance().add(amount));
        return toResponseDTO(accountRepository.save(account));
    }

    @Override
    @Transactional
    public AccountResponseDTO withdraw(Long id, BigDecimal amount) {
        Account account = findAccountOrThrow(id);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(id);
        }
        account.setBalance(account.getBalance().subtract(amount));
        return toResponseDTO(accountRepository.save(account));
    }

    @Override
    @Transactional
    public void transfer(TransferRequestDTO request) {
        Account source = findAccountOrThrow(request.getSourceAccountId());
        Account target = findAccountOrThrow(request.getTargetAccountId());

        if (source.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientFundsException(source.getId());
        }

        source.setBalance(source.getBalance().subtract(request.getAmount()));
        target.setBalance(target.getBalance().add(request.getAmount()));

        accountRepository.save(source);
        accountRepository.save(target);
    }

    private Account findAccountOrThrow(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
    }

    private AccountResponseDTO toResponseDTO(Account account) {
        return AccountResponseDTO.builder()
                .id(account.getId())
                .ownerName(account.getOwnerName())
                .iban(account.getIban())
                .balance(account.getBalance())
                .accountType(account.getAccountType())
                .createdAt(account.getCreatedAt())
                .build();
    }
}
