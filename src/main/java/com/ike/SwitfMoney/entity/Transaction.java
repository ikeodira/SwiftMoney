package com.ike.SwitfMoney.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions", indexes = {
        @Index(name = "idx_transaction_ref", columnList = "transactionReference"),
        @Index(name = "idx_source_account", columnList = "sourceAccountNumber"),
        @Index(name = "idx_dest_account", columnList = "destinationAccountNumber"),
        @Index(name = "idx_date_created", columnList = "dateCreated"),
        @Index(name = "idx_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long transactionId;

    @Column(unique = true, nullable = false, length = 50)
    private String transactionReference;

    @Column(nullable = false, length = 20)
    private String sourceAccountNumber;

    @Column(nullable = false, length = 20)
    private String destinationAccountNumber;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal transactionFee;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal billedAmount;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionStatus status;

    @Column(length = 500)
    private String statusMessage;

    @Column(nullable = false)
    private Boolean commissionWorthy = false;

    @Column(precision = 19, scale = 2)
    private BigDecimal commission;

    @Column(nullable = false)
    private LocalDateTime dateCreated;

    private LocalDateTime dateProcessed;

    @Column(nullable = false)
    private LocalDateTime lastUpdated;

    @PrePersist
    protected void onCreate() {
        dateCreated = LocalDateTime.now();
        lastUpdated = LocalDateTime.now();
        if (status == null) {
            status = TransactionStatus.PENDING;
        }
        if (commissionWorthy == null) {
            commissionWorthy = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        lastUpdated = LocalDateTime.now();
    }
}