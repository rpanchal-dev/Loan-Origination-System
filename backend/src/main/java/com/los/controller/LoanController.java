package com.los.controller;
import com.los.dto.Requests;
import com.los.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api")
public class LoanController {
 private final LoanService service;
 public LoanController(LoanService service){this.service=service;}
 @PostMapping("/loans") public Map<String,Object> apply(@Valid @RequestBody Requests.NewLoan r){return service.apply(r);}
 @GetMapping("/loans/my") public List<Map<String,Object>> mine(){return service.mine();}
 @GetMapping("/loans") public List<Map<String,Object>> all(){return service.all();}
 @GetMapping("/loans/{id}") public Map<String,Object> one(@PathVariable Long id){return service.view(service.accessible(id));}
 @PatchMapping("/loans/{id}/decision") public Map<String,Object> decision(@PathVariable Long id,@Valid @RequestBody Requests.Decision r){return service.decide(id,r);}
 @GetMapping("/loans/{id}/schedule") public List<Map<String,Object>> schedule(@PathVariable Long id){return service.schedule(id);}
 @GetMapping("/admin/dashboard") public Map<String,Long> dashboard(){return service.dashboard();}
}