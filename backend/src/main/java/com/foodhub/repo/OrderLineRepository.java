package com.foodhub.repo;
import com.foodhub.domain.OrderLine; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface OrderLineRepository extends JpaRepository<OrderLine,Long>{List<OrderLine> findByOrderId(Long orderId);}
