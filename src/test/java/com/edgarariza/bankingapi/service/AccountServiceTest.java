package com.edgarariza.bankingapi.service;

import com.edgarariza.bankingapi.dto.AccountRequestDTO;
import com.edgarariza.bankingapi.dto.AccountResponseDTO;
import com.edgarariza.bankingapi.dto.TransferRequestDTO;
import com.edgarariza.bankingapi.exception.AccountNotFoundException;
import com.edgarariza.bankingapi.exception.DuplicateIbanException;
import com.edgarariza.bankingapi.exception.InsufficientFundsException;
import com.edgarariza.bankingapi.model.Account;
import com.edgarariza.bankingapi.model.AccountType;
import com.edgarariza.bankingapi.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests de la capa de servicio, aislada de la base de datos mediante Mockito.
 * Cubren tanto el "camino feliz" como los casos de error más relevantes
 * en un dominio bancario: saldo insuficiente, IBAN duplicado y cuenta inexistente.
 */
@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountServiceImpl accountService;

    private Account existingAccount;

    @BeforeEach
    void setUp() {
        existingAccount = Account.builder()
                .id(1L)
                .ownerName("Edgar Ariza")
                .iban("ES9121000418450200051332")
                .balance(new BigDecimal("100.00"))
                .accountType(AccountType.CHECKING)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void deberiaCrearUnaCuentaCorrectamente() {
        AccountRequestDTO request = new AccountRequestDTO(
                "Edgar Ariza", "ES9121000418450200051332", new BigDecimal("100.00"), AccountType.CHECKING);

        when(accountRepository.existsByIban(request.getIban())).thenReturn(false);
        when(accountRepository.save(any(Account.class))).thenReturn(existingAccount);

        AccountResponseDTO result = accountService.createAccount(request);

        assertThat(result.getOwnerName()).isEqualTo("Edgar Ariza");
        assertThat(result.getBalance()).isEqualByComparingTo("100.00");
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void deberiaLanzarExcepcionSiElIbanYaExiste() {
        AccountRequestDTO request = new AccountRequestDTO(
                "Edgar Ariza", "ES9121000418450200051332", new BigDecimal("100.00"), AccountType.CHECKING);

        when(accountRepository.existsByIban(request.getIban())).thenReturn(true);

        assertThatThrownBy(() -> accountService.createAccount(request))
                .isInstanceOf(DuplicateIbanException.class);

        verify(accountRepository, never()).save(any());
    }

    @Test
    void deberiaLanzarExcepcionSiLaCuentaNoExiste() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.getAccountById(99L))
                .isInstanceOf(AccountNotFoundException.class);
    }

    @Test
    void deberiaAumentarElSaldoAlHacerUnDeposito() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(existingAccount));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AccountResponseDTO result = accountService.deposit(1L, new BigDecimal("50.00"));

        assertThat(result.getBalance()).isEqualByComparingTo("150.00");
    }

    @Test
    void deberiaLanzarExcepcionSiElSaldoEsInsuficienteAlRetirar() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(existingAccount));

        assertThatThrownBy(() -> accountService.withdraw(1L, new BigDecimal("500.00")))
                .isInstanceOf(InsufficientFundsException.class);

        verify(accountRepository, never()).save(any());
    }

    @Test
    void deberiaTransferirSaldoEntreDosCuentas() {
        Account targetAccount = Account.builder()
                .id(2L)
                .ownerName("Laura Gómez")
                .iban("ES1000492352082414205416")
                .balance(new BigDecimal("20.00"))
                .accountType(AccountType.SAVINGS)
                .createdAt(LocalDateTime.now())
                .build();

        TransferRequestDTO transferRequest = new TransferRequestDTO(1L, 2L, new BigDecimal("30.00"));

        when(accountRepository.findById(1L)).thenReturn(Optional.of(existingAccount));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(targetAccount));

        accountService.transfer(transferRequest);

        assertThat(existingAccount.getBalance()).isEqualByComparingTo("70.00");
        assertThat(targetAccount.getBalance()).isEqualByComparingTo("50.00");
        verify(accountRepository, times(2)).save(any(Account.class));
    }
}
