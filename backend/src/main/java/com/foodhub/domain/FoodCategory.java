package com.foodhub.domain;
import jakarta.persistence.*; import lombok.*;
@Entity @Table(name="food_categories",uniqueConstraints=@UniqueConstraint(columnNames={"restaurant_id","name"})) @Getter @Setter @NoArgsConstructor
public class FoodCategory { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @Column(nullable=false,length=80) private String name; @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="restaurant_id",nullable=false) private Restaurant restaurant; public FoodCategory(String name,Restaurant restaurant){this.name=name;this.restaurant=restaurant;} }
