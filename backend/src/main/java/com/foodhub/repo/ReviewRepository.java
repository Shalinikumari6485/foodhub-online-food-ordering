package com.foodhub.repo;
import com.foodhub.domain.Review; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface ReviewRepository extends JpaRepository<Review,Long>{List<Review> findByRestaurantId(Long restaurantId);boolean existsByOrderId(Long orderId);}
