package org.example.repository;

import org.example.entity.PaymentTransaction;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    Page<PaymentTransaction> findByUserId(Long userId, Pageable pageable);

    @Query("SELECT COALESCE(SUM(p.amount),0) FROM PaymentTransaction p")
    BigDecimal totalRevenue();

    org.example.entity.PaymentTransaction findByTransactionId(String transactionId);
}
