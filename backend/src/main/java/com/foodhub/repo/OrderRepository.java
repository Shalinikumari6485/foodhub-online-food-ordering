package com.foodhub.repo;
import com.foodhub.domain.CustomerOrder; import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
public interface OrderRepository extends JpaRepository<CustomerOrder,Long>,JpaSpecificationExecutor<CustomerOrder>{}
