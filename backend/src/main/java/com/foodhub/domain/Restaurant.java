package com.foodhub.domain;
import jakarta.persistence.*; import lombok.*;
@Entity @Table(name="restaurants",indexes=@Index(name="idx_restaurant_active_name",columnList="active,name")) @Getter @Setter @NoArgsConstructor
public class Restaurant {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=140) private String name; @Column(nullable=false,length=120) private String cuisine;
 @Column(nullable=false,length=180) private String address; @Column(length=800) private String description; @Column(length=500) private String imageUrl;
 private int deliveryMinutes=35; private int deliveryFeeCents=299; private boolean active=true;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="owner_id",nullable=false) private AppUser owner;
 public Restaurant(String name,String cuisine,String address,String description,String imageUrl,AppUser owner){this.name=name;this.cuisine=cuisine;this.address=address;this.description=description;this.imageUrl=imageUrl;this.owner=owner;}
}
