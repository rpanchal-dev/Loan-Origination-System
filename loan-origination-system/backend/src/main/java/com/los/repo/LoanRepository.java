package com.los.repo;
import com.los.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface LoanRepository extends JpaRepository<Loan,Long> {
 List<Loan> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
 long countByStatus(Loan.Status status);
}