package com.edgarariza.bankingapi.service;

import com.edgarariza.bankingapi.dto.*;

import java.math.BigDecimal;
import java.util.List;

public interface AccountService {

    AccountResponseDTO createAccount(AccountRequestDTO request);

    List<AccountResponseDTO> getAllAccounts();

    AccountResponseDTO getAccountById(Long id);

    AccountResponseDTO updateAccount(Long id, AccountUpdateDTO request);

    void deleteAccount(Long id);

    AccountResponseDTO deposit(Long id, BigDecimal amount);

    AccountResponseDTO withdraw(Long id, BigDecimal amount);

    void transfer(TransferRequestDTO request);
}
