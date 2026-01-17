package com.ike.SwitfMoney.dto;


import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferRequestDTO {

    @NotBlank(message = "Source account number is required")
    @Size(min = 10, max = 20, message = "Account number must be between 10 and 20 characters")
    private String sourceAccountNumber;

    @NotBlank(message = "Destination account number is required")
    @Size(min = 10, max = 20, message = "Account number must be between 10 and 20 characters")
    private String destinationAccountNumber;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Digits(integer = 17, fraction = 2, message = "Invalid amount format")
    private BigDecimal amount;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;
}