package com.foodhub.repo;
import com.foodhub.domain.MenuItem; import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
public interface MenuItemRepository extends JpaRepository<MenuItem,Long>,JpaSpecificationExecutor<MenuItem>{}
