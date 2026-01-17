package com.ike.SwitfMoney.config;

import com.ike.SwitfMoney.entity.Account;
import com.ike.SwitfMoney.entity.AccountStatus;
import com.ike.SwitfMoney.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final AccountRepository accountRepository;

    @Override
    public void run(String... args) {
        log.info("Initializing sample data...");

        // Create sample accounts
        createAccount("1234567890", "John Doe", new BigDecimal("50000.00"));
        createAccount("0987654321", "Jane Smith", new BigDecimal("75000.00"));
        createAccount("1122334455", "Bob Johnson", new BigDecimal("30000.00"));
        createAccount("5544332211", "Alice Williams", new BigDecimal("100000.00"));
        createAccount("6677889900", "Charlie Brown", new BigDecimal("25000.00"));

        log.info("Sample data initialization completed!");
    }

    private void createAccount(String accountNumber, String holderName, BigDecimal balance) {
        if (!accountRepository.existsByAccountNumber(accountNumber)) {
            Account account = new Account();
            account.setAccountNumber(accountNumber);
            account.setAccountHolderName(holderName);
            account.setBalance(balance);
            account.setStatus(AccountStatus.ACTIVE);
            accountRepository.save(account);
            log.info("Created account: {} for {}", accountNumber, holderName);
        }
    }
}