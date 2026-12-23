package com.los.controller;
import com.los.dto.Requests;
import com.los.model.User;
import com.los.repo.UserRepository;
import com.los.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final UserRepository users;private final PasswordEncoder encoder;private final JwtService jwt;
 public AuthController(UserRepository users,PasswordEncoder encoder,JwtService jwt){this.users=users;this.encoder=encoder;this.jwt=jwt;}
 @PostMapping("/register") public Map<String,Object> register(@Valid @RequestBody Requests.Register r){
  String email=r.email().trim().toLowerCase();
  if(users.existsByEmail(email)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already registered");
  User u=new User();u.name=r.name().trim();u.email=email;u.password=encoder.encode(r.password());users.save(u);
  return Map.of("token",jwt.generate(u.email),"name",u.name,"role",u.role.name());
 }
 @PostMapping("/login") public Map<String,Object> login(@Valid @RequestBody Requests.Login r){
  User u=users.findByEmail(r.email().trim().toLowerCase()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials"));
  if(!encoder.matches(r.password(),u.password)) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials");
  return Map.of("token",jwt.generate(u.email),"name",u.name,"role",u.role.name());
 }
}