package com.los.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="loan_applications")
public class Loan {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public User customer;
 @Column(nullable=false) public String loanType;
 @Column(nullable=false,precision=15,scale=2) public BigDecimal amount;
 @Column(nullable=false,precision=15,scale=2) public BigDecimal monthlyIncome;
 @Column(nullable=false) public Integer tenureMonths;
 @Column(nullable=false,precision=5,scale=2) public BigDecimal annualRate;
 @Enumerated(EnumType.STRING) public Status status=Status.PENDING;
 @Column(length=1000) public String decisionReason;
 public LocalDateTime createdAt=LocalDateTime.now();
 public LocalDateTime decidedAt;
 public enum Status {PENDING,APPROVED,REJECTED}
}