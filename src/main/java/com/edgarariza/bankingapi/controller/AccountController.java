package com.edgarariza.bankingapi.controller;

import com.edgarariza.bankingapi.dto.*;
import com.edgarariza.bankingapi.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Tag(name = "Cuentas", description = "Operaciones sobre cuentas bancarias")
public class AccountController {

    private final AccountService accountService;

    @Operation(summary = "Crear una nueva cuenta bancaria")
    @PostMapping
    public ResponseEntity<AccountResponseDTO> createAccount(@Valid @RequestBody AccountRequestDTO request) {
        AccountResponseDTO created = accountService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Listar todas las cuentas")
    @GetMapping
    public ResponseEntity<List<AccountResponseDTO>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }

    @Operation(summary = "Obtener una cuenta por id")
    @GetMapping("/{id}")
    public ResponseEntity<AccountResponseDTO> getAccountById(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getAccountById(id));
    }

    @Operation(summary = "Actualizar el titular de una cuenta")
    @PutMapping("/{id}")
    public ResponseEntity<AccountResponseDTO> updateAccount(@PathVariable Long id,
                                                              @Valid @RequestBody AccountUpdateDTO request) {
        return ResponseEntity.ok(accountService.updateAccount(id, request));
    }

    @Operation(summary = "Eliminar una cuenta")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        accountService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Depositar dinero en una cuenta")
    @PostMapping("/{id}/deposit")
    public ResponseEntity<AccountResponseDTO> deposit(@PathVariable Long id,
                                                        @Valid @RequestBody TransactionRequestDTO request) {
        return ResponseEntity.ok(accountService.deposit(id, request.getAmount()));
    }

    @Operation(summary = "Retirar dinero de una cuenta")
    @PostMapping("/{id}/withdraw")
    public ResponseEntity<AccountResponseDTO> withdraw(@PathVariable Long id,
                                                         @Valid @RequestBody TransactionRequestDTO request) {
        return ResponseEntity.ok(accountService.withdraw(id, request.getAmount()));
    }

    @Operation(summary = "Transferir dinero entre dos cuentas")
    @PostMapping("/transfer")
    public ResponseEntity<Void> transfer(@Valid @RequestBody TransferRequestDTO request) {
        accountService.transfer(request);
        return ResponseEntity.ok().build();
    }
}
