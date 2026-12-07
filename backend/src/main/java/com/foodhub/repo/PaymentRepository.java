package com.foodhub.repo;
import com.foodhub.domain.Payment; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface PaymentRepository extends JpaRepository<Payment,Long>{Optional<Payment> findByOrderId(Long orderId);}
