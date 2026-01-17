package com.ike.SwitfMoney.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionStatsDTO {
    // These must match the order of the SQL query exactly
    private Long totalCount;
    private Long successCount;
    private Long failedCount;
    private BigDecimal totalAmount;
    private BigDecimal totalFees;
    private BigDecimal totalCommissions;
    private Long commissionWorthyCount;
}