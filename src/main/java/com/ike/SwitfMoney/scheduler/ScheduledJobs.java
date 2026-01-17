package com.ike.SwitfMoney.scheduler;

import com.ike.SwitfMoney.service.SummaryService;
import com.ike.SwitfMoney.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ScheduledJobs {

    private final TransactionService transactionService;
    private final SummaryService summaryService;

    /**
     * Runs at 11:00 PM every day to calculate commissions
     * Cron expression: 0 0 23 * * ? (second minute hour day month weekday)
     */
    @Scheduled(cron = "${commission.calculation.cron}")
    public void calculateCommissionsJob() {
        log.info("=== Commission Calculation Job Started ===");
        try {
            transactionService.calculateCommissions();
            log.info("=== Commission Calculation Job Completed Successfully ===");
        } catch (Exception e) {
            log.error("Error in commission calculation job", e);
        }
    }

    /**
     * Runs at 11:30 PM every day to generate daily summary
     * Cron expression: 0 30 23 * * ? (second minute hour day month weekday)
     */
    @Scheduled(cron = "${summary.generation.cron}")
    public void generateDailySummaryJob() {
        log.info("=== Daily Summary Generation Job Started ===");
        try {
            summaryService.generateDailySummary();
            log.info("=== Daily Summary Generation Job Completed Successfully ===");
        } catch (Exception e) {
            log.error("Error in daily summary generation job", e);
        }
    }
}