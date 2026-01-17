package com.ike.SwitfMoney.repository;

import com.ike.SwitfMoney.dto.TransactionStatsDTO;
import com.ike.SwitfMoney.entity.Transaction;
import com.ike.SwitfMoney.entity.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("SELECT t FROM Transaction t WHERE " +
            "(t.sourceAccountNumber = :accountNumber OR t.destinationAccountNumber = :accountNumber)")
    List<Transaction> findByAccountNumber(@Param("accountNumber") String accountNumber);

    @Query("SELECT t FROM Transaction t WHERE t.dateCreated BETWEEN :startDate AND :endDate")
    List<Transaction> findByDateRange(@Param("startDate") LocalDateTime startDate,
                                      @Param("endDate") LocalDateTime endDate);

@Query("""
SELECT t FROM Transaction t WHERE
(:status IS NULL OR t.status = :status) AND
(:accountNumber IS NULL OR t.sourceAccountNumber = :accountNumber OR t.destinationAccountNumber = :accountNumber) AND
(CAST(:startDate AS timestamp) IS NULL OR t.dateCreated >= :startDate) AND
(CAST(:endDate AS timestamp) IS NULL OR t.dateCreated <= :endDate)
""")
List<Transaction> findByFilters(
        @Param("status") TransactionStatus status,
        @Param("accountNumber") String accountNumber,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
);


    @Query("SELECT t FROM Transaction t WHERE t.status = :status AND " +
            "(t.commissionWorthy = false OR t.commissionWorthy IS NULL)")
    List<Transaction> findUnprocessedSuccessfulTransactions(@Param("status") TransactionStatus status);


    @Query("SELECT new com.ike.SwitfMoney.dto.TransactionStatsDTO(" +
            "COUNT(t), " +
            "SUM(CASE WHEN t.status = 'SUCCESS' THEN 1 ELSE 0 END), " +
            "SUM(CASE WHEN t.status = 'FAILED' THEN 1 ELSE 0 END), " +
            "COALESCE(SUM(CASE WHEN t.status = 'SUCCESS' THEN t.amount ELSE 0 END), 0), " +
            "COALESCE(SUM(CASE WHEN t.status = 'SUCCESS' THEN t.transactionFee ELSE 0 END), 0), " +
            "COALESCE(SUM(CASE WHEN t.status = 'SUCCESS' AND t.commissionWorthy = true THEN t.commission ELSE 0 END), 0), " +
            "SUM(CASE WHEN t.status = 'SUCCESS' AND t.commissionWorthy = true THEN 1 ELSE 0 END)) " +
            "FROM Transaction t WHERE t.dateCreated BETWEEN :start AND :end")
    TransactionStatsDTO getStatsForDateRange(LocalDateTime start, LocalDateTime end);
}
