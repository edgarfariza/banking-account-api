package com.edgarariza.bankingapi.dto;

import com.edgarariza.bankingapi.model.AccountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountRequestDTO {

    @NotBlank(message = "El nombre del titular es obligatorio")
    private String ownerName;

    @NotBlank(message = "El IBAN es obligatorio")
    @Pattern(regexp = "^[A-Z]{2}\\d{2}[A-Z0-9]{10,30}$", message = "El IBAN no tiene un formato válido")
    private String iban;

    @NotNull(message = "El saldo inicial es obligatorio (puede ser 0)")
    @DecimalMin(value = "0.0", inclusive = true, message = "El saldo inicial no puede ser negativo")
    private BigDecimal initialBalance;

    @NotNull(message = "El tipo de cuenta es obligatorio (CHECKING o SAVINGS)")
    private AccountType accountType;
}
