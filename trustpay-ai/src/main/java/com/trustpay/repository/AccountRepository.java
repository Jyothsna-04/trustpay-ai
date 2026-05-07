package com.trustpay.repository;

import com.trustpay.model.Account;
import com.trustpay.model.Customer;
import com.trustpay.enums.AccountType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNumber(String accountNumber);

    List<Account> findByCustomer(Customer customer);

    List<Account> findByCustomerId(Long customerId);

    List<Account> findByAccountType(AccountType accountType);

    List<Account> findByActiveTrue();

    @Query("SELECT SUM(a.balance) FROM Account a WHERE a.active = true")
    BigDecimal getTotalAssetsUnderManagement();

    @Query("SELECT COUNT(a) FROM Account a WHERE a.active = true")
    long countActiveAccounts();

    @Query("SELECT a FROM Account a WHERE a.balance < :threshold AND a.active = true")
    List<Account> findLowBalanceAccounts(BigDecimal threshold);
}
