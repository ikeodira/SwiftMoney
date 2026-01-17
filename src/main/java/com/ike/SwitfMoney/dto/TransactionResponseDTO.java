package com.ike.SwitfMoney.dto;

import com.ike.SwitfMoney.entity.TransactionStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponseDTO {
    private Long transactionId;
    private String transactionReference;
    private String sourceAccountNumber;
    private String destinationAccountNumber;
    private BigDecimal amount;
    private BigDecimal transactionFee;
    private BigDecimal billedAmount;
    private String description;
    private TransactionStatus status;
    private String statusMessage;
    private Boolean commissionWorthy;
    private BigDecimal commission;
    private LocalDateTime dateCreated;
    private LocalDateTime dateProcessed;
}