package com.navalha.modules.cash;

import com.navalha.modules.cash.domain.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, String> {

    List<Payment> findByCashSessionId(String cashSessionId);
}
