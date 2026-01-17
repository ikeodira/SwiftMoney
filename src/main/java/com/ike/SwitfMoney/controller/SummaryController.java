package com.ike.SwitfMoney.controller;

import com.ike.SwitfMoney.dto.SummaryResponseDTO;
import com.ike.SwitfMoney.service.SummaryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/summary")
@RequiredArgsConstructor
@Slf4j
public class SummaryController {

    private final SummaryService summaryService;

    /**
     * Endpoint to retrieve PRODUCED summary for a specific date
     * GET /api/summary?date=2025-01-15
     * If date is not provided, uses today's date
     *
     * This ONLY retrieves already-generated summaries.
     * If summary doesn't exist, returns 404 with instructions to generate it.
     */
    @GetMapping
    public ResponseEntity<?> getSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        LocalDate summaryDate = date != null ? date : LocalDate.now();
        log.info("Fetching summary for date: {}", summaryDate);

        try {
            SummaryResponseDTO summary = summaryService.getSummaryForDate(summaryDate);
            return ResponseEntity.ok(summary);
        } catch (RuntimeException e) {
            log.warn("Summary not found for date: {}", summaryDate);
            return ResponseEntity.status(404).body(Map.of(
                    "error", "Summary not found",
                    "message", e.getMessage(),
                    "date", summaryDate,
                    "suggestion", "Use POST /api/summary/generate?date=" + summaryDate + " to generate the summary"
            ));
        }
    }

    /**
     * Manually PRODUCE/Generate summary for a specific date
     * POST /api/summary/generate?date=2025-01-15
     *
     * This creates/regenerates the summary and saves it to the database.
     * Use this to manually trigger summary generation for any date.
     */
    @PostMapping("/generate")
    public ResponseEntity<SummaryResponseDTO> generateSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        LocalDate summaryDate = date != null ? date : LocalDate.now();
        log.info("Manually generating summary for date: {}", summaryDate);

        // Check if it already exists
        if (summaryService.summaryExists(summaryDate)) {
            log.info("Summary already exists for {}. Regenerating...", summaryDate);
        }

        SummaryResponseDTO summary = summaryService.generateSummary(summaryDate);
        log.info("Summary produced successfully for date: {}", summaryDate);
        return ResponseEntity.ok(summary);
    }
}