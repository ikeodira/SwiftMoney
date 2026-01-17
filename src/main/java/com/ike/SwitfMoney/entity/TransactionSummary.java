package com.ike.SwitfMoney.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "transaction_summaries", indexes = {
        @Index(name = "idx_summary_date", columnList = "summaryDate")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long summaryId;

    @Column(unique = true, nullable = false)
    private LocalDate summaryDate;

    @Column(nullable = false)
    private Integer totalTransactions;

    @Column(nullable = false)
    private Integer successfulTransactions;

    @Column(nullable = false)
    private Integer failedTransactions;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalAmount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalFees;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalCommissions;

    @Column(nullable = false)
    private Integer commissionWorthyCount;

    @Column(nullable = false)
    private LocalDateTime generatedDate;

    @PrePersist
    protected void onCreate() {
        generatedDate = LocalDateTime.now();
    }
}