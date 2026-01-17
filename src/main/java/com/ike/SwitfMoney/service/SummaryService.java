package com.ike.SwitfMoney.service;


import com.ike.SwitfMoney.dto.SummaryResponseDTO;
import com.ike.SwitfMoney.entity.Transaction;
import com.ike.SwitfMoney.entity.TransactionStatus;
import com.ike.SwitfMoney.entity.TransactionSummary;
import com.ike.SwitfMoney.repository.TransactionRepository;
import com.ike.SwitfMoney.repository.TransactionSummaryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SummaryService {

    private final TransactionRepository transactionRepository;
    private final TransactionSummaryRepository summaryRepository;

    @Transactional
    public SummaryResponseDTO generateSummary(LocalDate date) {
        log.info("Generating summary for date: {}", date);

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

        List<Transaction> transactions = transactionRepository.findByDateRange(startOfDay, endOfDay);

        int totalTransactions = transactions.size();
        int successfulTransactions = 0;
        int failedTransactions = 0;
        int commissionWorthyCount = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal totalFees = BigDecimal.ZERO;
        BigDecimal totalCommissions = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
            if (transaction.getStatus() == TransactionStatus.SUCCESS) {
                successfulTransactions++;
                totalAmount = totalAmount.add(transaction.getAmount());
                totalFees = totalFees.add(transaction.getTransactionFee());

                if (Boolean.TRUE.equals(transaction.getCommissionWorthy())) {
                    commissionWorthyCount++;
                    if (transaction.getCommission() != null) {
                        totalCommissions = totalCommissions.add(transaction.getCommission());
                    }
                }
            } else if (transaction.getStatus() == TransactionStatus.FAILED) {
                failedTransactions++;
            }
        }

        // Save or update summary
        TransactionSummary summary = summaryRepository.findBySummaryDate(date)
                .orElse(new TransactionSummary());

        summary.setSummaryDate(date);
        summary.setTotalTransactions(totalTransactions);
        summary.setSuccessfulTransactions(successfulTransactions);
        summary.setFailedTransactions(failedTransactions);
        summary.setTotalAmount(totalAmount);
        summary.setTotalFees(totalFees);
        summary.setTotalCommissions(totalCommissions);
        summary.setCommissionWorthyCount(commissionWorthyCount);

        summaryRepository.save(summary);

        log.info("Summary generated: {} total transactions, {} successful, {} failed",
                totalTransactions, successfulTransactions, failedTransactions);

        return mapToDTO(summary);
    }

    /**
     * Get existing summary for a specific date
     * This ONLY retrieves already-produced summaries from the database
     */
    public SummaryResponseDTO getSummaryForDate(LocalDate date) {
        TransactionSummary summary = summaryRepository.findBySummaryDate(date)
                .orElseThrow(() -> new RuntimeException(
                        "Summary not found for date: " + date +
                                ". Use POST /api/summary/generate?date=" + date + " to generate it."
                ));
        return mapToDTO(summary);
    }

    /**
     * Check if summary exists for a date
     */
    public boolean summaryExists(LocalDate date) {
        return summaryRepository.existsBySummaryDate(date);
    }

    /**
     * Scheduled job method - generates summary for the previous day
     * This runs automatically and PRODUCES the summary in the database
     */
    public void generateDailySummary() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        log.info("Scheduled job: Generating summary for {}", yesterday);

        // Check if summary already exists
        if (summaryRepository.existsBySummaryDate(yesterday)) {
            log.info("Summary for {} already exists. Regenerating...", yesterday);
        }

        generateSummary(yesterday);
        log.info("Summary for {} has been produced and saved to database", yesterday);
    }

    private SummaryResponseDTO mapToDTO(TransactionSummary summary) {
        SummaryResponseDTO dto = new SummaryResponseDTO();
        dto.setSummaryDate(summary.getSummaryDate());
        dto.setTotalTransactions(summary.getTotalTransactions());
        dto.setSuccessfulTransactions(summary.getSuccessfulTransactions());
        dto.setFailedTransactions(summary.getFailedTransactions());
        dto.setTotalAmount(summary.getTotalAmount());
        dto.setTotalFees(summary.getTotalFees());
        dto.setTotalCommissions(summary.getTotalCommissions());
        dto.setCommissionWorthyCount(summary.getCommissionWorthyCount());
        dto.setGeneratedDate(summary.getGeneratedDate());
        return dto;
    }
}