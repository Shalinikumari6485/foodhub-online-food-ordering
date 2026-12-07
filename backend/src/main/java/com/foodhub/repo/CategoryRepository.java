package com.foodhub.repo;
import com.foodhub.domain.FoodCategory; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface CategoryRepository extends JpaRepository<FoodCategory,Long>{List<FoodCategory> findByRestaurantId(Long restaurantId);}
