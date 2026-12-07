package com.foodhub.repo;
import com.foodhub.domain.DeliveryAssignment; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface DeliveryRepository extends JpaRepository<DeliveryAssignment,Long>{List<DeliveryAssignment> findByPartnerEmailIgnoreCase(String email);Optional<DeliveryAssignment> findByOrderId(Long orderId);}
