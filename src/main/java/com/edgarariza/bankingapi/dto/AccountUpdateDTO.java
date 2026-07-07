package com.edgarariza.bankingapi.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountUpdateDTO {

    @NotBlank(message = "El nombre del titular es obligatorio")
    private String ownerName;
}
