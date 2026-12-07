package com.foodhub.domain;
import com.foodhub.domain.Enums.Role;
import jakarta.persistence.*; import lombok.*; import java.time.Instant;
@Entity @Table(name="users") @Getter @Setter @NoArgsConstructor
public class AppUser {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=190) private String email;
 @Column(nullable=false) private String passwordHash;
 @Column(nullable=false,length=100) private String fullName;
 @Column(length=30) private String phone;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private Role role;
 @Column(nullable=false) private boolean enabled=true;
 @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
 public AppUser(String email,String hash,String fullName,Role role){this.email=email;this.passwordHash=hash;this.fullName=fullName;this.role=role;}
}
