package com.foodhub.api;
import com.foodhub.domain.*; import com.foodhub.domain.Enums.Role; import com.foodhub.repo.UserRepository; import com.foodhub.security.JwtService; import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.slf4j.*; import org.springframework.http.*; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException; import java.util.*;
@RestController @RequestMapping("/api/v1/auth")
public class AuthController {
 private static final Logger log=LoggerFactory.getLogger(AuthController.class); private final UserRepository users;private final PasswordEncoder encoder;private final JwtService jwt;
 public AuthController(UserRepository users,PasswordEncoder encoder,JwtService jwt){this.users=users;this.encoder=encoder;this.jwt=jwt;}
 public record Register(@Email @NotBlank String email,@Size(min=8,max=72) String password,@NotBlank @Size(min=2,max=100) String fullName,@NotNull Role role){}
 public record Login(@Email @NotBlank String email,@NotBlank String password){}
 @PostMapping("/register") public ResponseEntity<?> register(@Valid @RequestBody Register r){if(r.role()==Role.ADMIN)throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Admin accounts cannot self-register");if(users.existsByEmailIgnoreCase(r.email()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already registered");AppUser u=users.save(new AppUser(r.email().toLowerCase(Locale.ROOT),encoder.encode(r.password()),r.fullName(),r.role()));log.info("Registered user id={} role={}",u.getId(),u.getRole());return ResponseEntity.status(201).body(auth(u));}
 @PostMapping("/login") public Map<String,Object> login(@Valid @RequestBody Login r){AppUser u=users.findByEmailIgnoreCase(r.email()).orElse(null);if(u==null||!u.isEnabled()||!encoder.matches(r.password(),u.getPasswordHash())){log.warn("Login rejected for supplied email (value omitted)");throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password");}log.info("Successful login userId={} role={}",u.getId(),u.getRole());return auth(u);}
 @GetMapping("/me") public Map<String,Object> me(org.springframework.security.core.Authentication a){AppUser u=users.findByEmailIgnoreCase(a.getName()).orElseThrow();return profile(u);}
 private Map<String,Object> auth(AppUser u){return Map.of("token",jwt.issue(u),"user",profile(u));}
 private Map<String,Object> profile(AppUser u){return Map.of("id",u.getId(),"email",u.getEmail(),"fullName",u.getFullName(),"role",u.getRole().name());}
}
