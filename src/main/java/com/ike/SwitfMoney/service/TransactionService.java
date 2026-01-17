package com.ike.SwitfMoney.service;

import com.ike.SwitfMoney.dto.*;
import com.ike.SwitfMoney.entity.*;
import com.ike.SwitfMoney.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    @Value("${transaction.fee.percentage}")
    private BigDecimal feePercentage;

    @Value("${transaction.fee.max}")
    private BigDecimal maxFee;

    @Value("${transaction.commission.percentage}")
    private BigDecimal commissionPercentage;

    @Transactional
    public TransferResponseDTO processTransfer(TransferRequestDTO request) {
        log.info("Processing transfer from {} to {} for amount {}",
                request.getSourceAccountNumber(),
                request.getDestinationAccountNumber(),
                request.getAmount());

        // Validate accounts
        Account sourceAccount = accountRepository.findByAccountNumber(request.getSourceAccountNumber())
                .orElseThrow(() -> new RuntimeException("Source account not found"));

        Account destinationAccount = accountRepository.findByAccountNumber(request.getDestinationAccountNumber())
                .orElseThrow(() -> new RuntimeException("Destination account not found"));

        if (sourceAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new RuntimeException("Source account is not active");
        }

        if (destinationAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new RuntimeException("Destination account is not active");
        }

        if (request.getSourceAccountNumber().equals(request.getDestinationAccountNumber())) {
            throw new RuntimeException("Cannot transfer to the same account");
        }

        // Calculate fee
        BigDecimal fee = calculateTransactionFee(request.getAmount());
        BigDecimal billedAmount = request.getAmount().add(fee);

        // Check balance
        if (sourceAccount.getBalance().compareTo(billedAmount) < 0) {
            Transaction failedTransaction = createTransaction(request, fee, billedAmount,
                    TransactionStatus.FAILED,
                    "Insufficient balance");
            transactionRepository.save(failedTransaction);
            return mapToTransferResponse(failedTransaction);
        }

        // Process transfer
        sourceAccount.setBalance(sourceAccount.getBalance().subtract(billedAmount));
        destinationAccount.setBalance(destinationAccount.getBalance().add(request.getAmount()));

        accountRepository.save(sourceAccount);
        accountRepository.save(destinationAccount);

        Transaction transaction = createTransaction(request, fee, billedAmount,
                TransactionStatus.SUCCESS,
                "Transfer successful");
        transaction.setDateProcessed(LocalDateTime.now());
        transactionRepository.save(transaction);

        log.info("Transfer completed successfully. Reference: {}", transaction.getTransactionReference());
        return mapToTransferResponse(transaction);
    }

    private Transaction createTransaction(TransferRequestDTO request, BigDecimal fee,
                                          BigDecimal billedAmount, TransactionStatus status,
                                          String statusMessage) {
        Transaction transaction = new Transaction();
        transaction.setTransactionReference(generateTransactionReference());
        transaction.setSourceAccountNumber(request.getSourceAccountNumber());
        transaction.setDestinationAccountNumber(request.getDestinationAccountNumber());
        transaction.setAmount(request.getAmount());
        transaction.setTransactionFee(fee);
        transaction.setBilledAmount(billedAmount);
        transaction.setDescription(request.getDescription());
        transaction.setStatus(status);
        transaction.setStatusMessage(statusMessage);
        return transaction;
    }

    private BigDecimal calculateTransactionFee(BigDecimal amount) {
        BigDecimal fee = amount.multiply(feePercentage).setScale(2, RoundingMode.HALF_UP);
        return fee.compareTo(maxFee) > 0 ? maxFee : fee;
    }

    private String generateTransactionReference() {
        return "TXN" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public List<TransactionResponseDTO> getTransactions(TransactionStatus status, String accountNumber,
                                                        LocalDateTime startDate, LocalDateTime endDate) {
        List<Transaction> transactions = transactionRepository.findByFilters(status, accountNumber, startDate, endDate);
        return transactions.stream()
                .map(this::mapToTransactionResponse)
                .collect(Collectors.toList());
    }


    @Transactional
    public void calculateCommissions() {
        log.info("Starting commission calculation job");
        List<Transaction> transactions = transactionRepository.findUnprocessedSuccessfulTransactions(TransactionStatus.SUCCESS);

        int count = 0;
        for (Transaction transaction : transactions) {
            BigDecimal commission = transaction.getTransactionFee()
                    .multiply(commissionPercentage)
                    .setScale(2, RoundingMode.HALF_UP);

            transaction.setCommission(commission);
            transaction.setCommissionWorthy(true);
            transactionRepository.save(transaction);
            count++;
        }

        log.info("Commission calculation completed. Processed {} transactions", count);
    }

    private TransferResponseDTO mapToTransferResponse(Transaction transaction) {
        TransferResponseDTO dto = new TransferResponseDTO();
        dto.setTransactionReference(transaction.getTransactionReference());
        dto.setSourceAccountNumber(transaction.getSourceAccountNumber());
        dto.setDestinationAccountNumber(transaction.getDestinationAccountNumber());
        dto.setAmount(transaction.getAmount());
        dto.setTransactionFee(transaction.getTransactionFee());
        dto.setBilledAmount(transaction.getBilledAmount());
        dto.setDescription(transaction.getDescription());
        dto.setStatus(transaction.getStatus());
        dto.setStatusMessage(transaction.getStatusMessage());
        dto.setDateCreated(transaction.getDateCreated());
        return dto;
    }

    private TransactionResponseDTO mapToTransactionResponse(Transaction transaction) {
        TransactionResponseDTO dto = new TransactionResponseDTO();
        dto.setTransactionId(transaction.getTransactionId());
        dto.setTransactionReference(transaction.getTransactionReference());
        dto.setSourceAccountNumber(transaction.getSourceAccountNumber());
        dto.setDestinationAccountNumber(transaction.getDestinationAccountNumber());
        dto.setAmount(transaction.getAmount());
        dto.setTransactionFee(transaction.getTransactionFee());
        dto.setBilledAmount(transaction.getBilledAmount());
        dto.setDescription(transaction.getDescription());
        dto.setStatus(transaction.getStatus());
        dto.setStatusMessage(transaction.getStatusMessage());
        dto.setCommissionWorthy(transaction.getCommissionWorthy());
        dto.setCommission(transaction.getCommission());
        dto.setDateCreated(transaction.getDateCreated());
        dto.setDateProcessed(transaction.getDateProcessed());
        return dto;
    }
}