package com.ike.SwitfMoney.repository;

import com.ike.SwitfMoney.entity.TransactionSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface TransactionSummaryRepository extends JpaRepository<TransactionSummary, Long> {
    Optional<TransactionSummary> findBySummaryDate(LocalDate summaryDate);
    boolean existsBySummaryDate(LocalDate summaryDate);
}