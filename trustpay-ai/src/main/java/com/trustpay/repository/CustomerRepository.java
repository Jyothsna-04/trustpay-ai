package com.trustpay.repository;

import com.trustpay.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByCustomerId(String customerId);

    Optional<Customer> findByEmail(String email);

    List<Customer> findByActiveTrue();

    List<Customer> findByKycStatus(String kycStatus);

    @Query("SELECT c FROM Customer c WHERE c.riskScore >= :threshold ORDER BY c.riskScore DESC")
    List<Customer> findHighRiskCustomers(double threshold);

    @Query("SELECT COUNT(c) FROM Customer c WHERE c.active = true")
    long countActiveCustomers();

    @Query("SELECT COUNT(c) FROM Customer c WHERE c.kycStatus = 'VERIFIED'")
    long countVerifiedCustomers();
}
