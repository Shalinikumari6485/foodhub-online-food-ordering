package com.foodhub.api;
import com.foodhub.service.FoodService; import com.foodhub.service.CategoryService; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/v1")
public class CatalogController {
 private final FoodService food;private final CategoryService categoryService;
 public CatalogController(FoodService food,CategoryService categoryService){this.food=food;this.categoryService=categoryService;}
 @GetMapping("/restaurants") public Map<String,Object> restaurants(@RequestParam(required=false)String q,@RequestParam(required=false)String cuisine,@RequestParam(required=false)Integer maxDeliveryFeeCents,@RequestParam(required=false)Boolean vegetarian,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size,@RequestParam(defaultValue="name,asc")String sort){return food.restaurantPage(q,cuisine,maxDeliveryFeeCents,vegetarian,page,size,sort);}
 @GetMapping("/restaurants/{id}") public Map<String,Object> restaurant(@PathVariable Long id){return food.restaurant(id);}
 @GetMapping("/restaurants/{id}/menu") public Map<String,Object> menu(@PathVariable Long id,@RequestParam(required=false)String q,@RequestParam(required=false)Long categoryId,@RequestParam(required=false)Boolean vegetarian,@RequestParam(required=false)Integer minPriceCents,@RequestParam(required=false)Integer maxPriceCents,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="100")int size,@RequestParam(defaultValue="name,asc")String sort){return food.menuPage(id,q,categoryId,vegetarian,minPriceCents,maxPriceCents,page,size,sort);}
 @GetMapping("/menu") public Map<String,Object> searchMenu(@RequestParam Long restaurantId,@RequestParam(required=false)String q,@RequestParam(required=false)Long categoryId,@RequestParam(required=false)Boolean vegetarian,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size,@RequestParam(defaultValue="name,asc")String sort){return food.menuPage(restaurantId,q,categoryId,vegetarian,null,null,page,size,sort);}
 @GetMapping("/restaurants/{id}/categories") public List<Map<String,Object>> categories(@PathVariable Long id){return categoryService.byRestaurant(id);}
}
