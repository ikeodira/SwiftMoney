package com.ike.SwitfMoney.controller;


import com.ike.SwitfMoney.dto.TransactionResponseDTO;
import com.ike.SwitfMoney.dto.TransferRequestDTO;
import com.ike.SwitfMoney.dto.TransferResponseDTO;
import com.ike.SwitfMoney.entity.TransactionStatus;
import com.ike.SwitfMoney.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
        import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Slf4j
public class TransactionController {

    private final TransactionService transactionService;

    /**
     * Endpoint 1: Process transfer request
     * POST /api/transactions/transfer
     */
    @PostMapping("/transfer")
    public ResponseEntity<TransferResponseDTO> transfer(@Valid @RequestBody TransferRequestDTO request) {
        try {
            log.info("Received transfer request: {}", request);
            TransferResponseDTO response = transactionService.processTransfer(request);
            HttpStatus status = response.getStatus() == TransactionStatus.SUCCESS
                    ? HttpStatus.OK
                    : HttpStatus.BAD_REQUEST;
            return ResponseEntity.status(status).body(response);
        } catch (Exception e) {
            log.error("Error processing transfer", e);
            TransferResponseDTO errorResponse = new TransferResponseDTO();
            errorResponse.setStatus(TransactionStatus.FAILED);
            errorResponse.setStatusMessage(e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    /**
     * Endpoint 2: Retrieve transactions with optional filters
     * GET /api/transactions?status=SUCCESS&accountNumber=1234567890&startDate=2025-01-01T00:00:00&endDate=2025-01-31T23:59:59
     */
    @GetMapping
    public ResponseEntity<List<TransactionResponseDTO>> getTransactions(
            @RequestParam(required = false) TransactionStatus status,
            @RequestParam(required = false) String accountNumber,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        log.info("Fetching transactions with filters - status: {}, accountNumber: {}, startDate: {}, endDate: {}",
                status, accountNumber, startDate, endDate);

        List<TransactionResponseDTO> transactions = transactionService.getTransactions(status, accountNumber, startDate, endDate);
        return ResponseEntity.ok(transactions);
    }

}