package com.los.service;
import com.los.dto.Requests;
import com.los.model.*;
import com.los.repo.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.*;
import java.time.LocalDateTime;
import java.util.*;
@Service
public class LoanService {
 private final LoanRepository loans;private final UserRepository users;
 public LoanService(LoanRepository loans,UserRepository users){this.loans=loans;this.users=users;}
 public User current(){
  var auth=SecurityContextHolder.getContext().getAuthentication();
  if(auth==null)throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
  return users.findByEmail(auth.getName()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));
 }
 public boolean staff(User u){return u.role!=User.Role.CUSTOMER;}
 public Map<String,Object> view(Loan l){
  Map<String,Object> m=new LinkedHashMap<>();
  m.put("id",l.id);m.put("customerName",l.customer.name);m.put("customerEmail",l.customer.email);
  m.put("loanType",l.loanType);m.put("amount",l.amount);m.put("monthlyIncome",l.monthlyIncome);
  m.put("tenureMonths",l.tenureMonths);m.put("annualRate",l.annualRate);
  m.put("status",l.status);m.put("decisionReason",l.decisionReason);m.put("createdAt",l.createdAt);
  return m;
 }
 @Transactional public Map<String,Object> apply(Requests.NewLoan r){
  User u=current();
  if(staff(u))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Customer only");
  Loan l=new Loan();l.customer=u;l.loanType=r.loanType().trim();l.amount=r.amount();l.monthlyIncome=r.monthlyIncome();l.tenureMonths=r.tenureMonths();
  l.annualRate=new BigDecimal("10.50");return view(loans.save(l));
 }
 @Transactional(readOnly=true) public List<Map<String,Object>> mine(){
  User u=current();
  return loans.findByCustomerIdOrderByCreatedAtDesc(u.id).stream().map(this::view).toList();
 }
 @Transactional(readOnly=true) public List<Map<String,Object>> all(){
  if(!staff(current()))throw new ResponseStatusException(HttpStatus.FORBIDDEN);
  return loans.findAll().stream().map(this::view).toList();
 }
 @Transactional(readOnly=true) public Loan accessible(Long id){
  User u=current();
  Loan l=loans.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Loan not found"));
  if(!staff(u)&&!l.customer.id.equals(u.id))throw new ResponseStatusException(HttpStatus.FORBIDDEN);
  return l;
 }
 @Transactional public Map<String,Object> decide(Long id,Requests.Decision d){
  if(!staff(current()))throw new ResponseStatusException(HttpStatus.FORBIDDEN);
  Loan l=accessible(id);
  if(l.status!=Loan.Status.PENDING)throw new ResponseStatusException(HttpStatus.CONFLICT,"Already decided");
  if(!d.approved()&&(d.reason()==null||d.reason().isBlank()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Rejection reason required");
  l.status=d.approved()?Loan.Status.APPROVED:Loan.Status.REJECTED;
  l.decisionReason=d.reason();l.decidedAt=LocalDateTime.now();
  return view(loans.save(l));
 }
 @Transactional(readOnly=true) public List<Map<String,Object>> schedule(Long id){
  Loan l=accessible(id);
  if(l.status!=Loan.Status.APPROVED)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Loan not approved");
  BigDecimal monthlyRate=l.annualRate.divide(new BigDecimal("1200"),16,RoundingMode.HALF_UP);
  double r=monthlyRate.doubleValue(),n=l.tenureMonths;
  BigDecimal payment=BigDecimal.valueOf(l.amount.doubleValue()*r*Math.pow(1+r,n)/(Math.pow(1+r,n)-1)).setScale(2,RoundingMode.HALF_UP);
  BigDecimal balance=l.amount;
  List<Map<String,Object>> rows=new ArrayList<>();
  for(int i=1;i<=l.tenureMonths;i++){
   BigDecimal interest=balance.multiply(monthlyRate).setScale(2,RoundingMode.HALF_UP);
   BigDecimal principal=payment.subtract(interest);
   if(i==l.tenureMonths||principal.compareTo(balance)>0)principal=balance;
   BigDecimal installment=principal.add(interest);
   balance=balance.subtract(principal).max(BigDecimal.ZERO);
   rows.add(Map.of("month",i,"payment",installment,"principal",principal,"interest",interest,"balance",balance));
  }
  return rows;
 }
 @Transactional(readOnly=true) public Map<String,Long> dashboard(){
  if(!staff(current()))throw new ResponseStatusException(HttpStatus.FORBIDDEN);
  return Map.of("total",loans.count(),"pending",loans.countByStatus(Loan.Status.PENDING),
   "approved",loans.countByStatus(Loan.Status.APPROVED),"rejected",loans.countByStatus(Loan.Status.REJECTED));
 }
}