package com.trustpay.service;

import com.trustpay.model.Account;
import com.trustpay.model.Customer;
import com.trustpay.repository.AccountRepository;
import com.trustpay.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository  accountRepository;
    private final CustomerRepository customerRepository;
    private final AuditService       auditService;

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public List<Account> getActiveAccounts() {
        return accountRepository.findByActiveTrue();
    }

    public Optional<Account> findByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber);
    }

    public List<Account> getAccountsByCustomer(Long customerId) {
        return accountRepository.findByCustomerId(customerId);
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Optional<Customer> findCustomerById(String customerId) {
        return customerRepository.findByCustomerId(customerId);
    }

    public List<Customer> getHighRiskCustomers() {
        return customerRepository.findHighRiskCustomers(65.0);
    }

    public BigDecimal getTotalAUM() {
        BigDecimal aum = accountRepository.getTotalAssetsUnderManagement();
        return aum != null ? aum : BigDecimal.ZERO;
    }

    public long countActiveAccounts() {
        return accountRepository.countActiveAccounts();
    }

    public long countActiveCustomers() {
        return customerRepository.countActiveCustomers();
    }

    public long countVerifiedCustomers() {
        return customerRepository.countVerifiedCustomers();
    }

    @Transactional
    @SuppressWarnings("null")
    public void updateCustomerRiskScore(Long customerId, BigDecimal newScore) {
        customerRepository.findById(customerId).ifPresent(c -> {
            BigDecimal oldScore = c.getRiskScore();
            c.setRiskScore(newScore);
            customerRepository.save(c);
            auditService.log("CUSTOMER_RISK_UPDATED", "CUSTOMER",
                    c.getCustomerId(), "RISK_ENGINE",
                    String.format("Risk score updated from %.2f to %.2f", oldScore, newScore),
                    "INFO");
        });
    }
}
