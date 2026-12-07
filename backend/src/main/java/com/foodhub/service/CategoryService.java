package com.foodhub.service;
import com.foodhub.domain.FoodCategory; import com.foodhub.repo.CategoryRepository; import org.springframework.stereotype.Service; import java.util.*;
@Service public class CategoryService {private final CategoryRepository repo;public CategoryService(CategoryRepository r){repo=r;}public List<Map<String,Object>> byRestaurant(Long id){return repo.findByRestaurantId(id).stream().map(c->Map.<String,Object>of("id",c.getId(),"name",c.getName(),"restaurantId",c.getRestaurant().getId())).toList();}}
