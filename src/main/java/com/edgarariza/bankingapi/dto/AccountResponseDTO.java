package com.edgarariza.bankingapi.dto;

import com.edgarariza.bankingapi.model.AccountType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountResponseDTO {
    private Long id;
    private String ownerName;
    private String iban;
    private BigDecimal balance;
    private AccountType accountType;
    private LocalDateTime createdAt;
}
