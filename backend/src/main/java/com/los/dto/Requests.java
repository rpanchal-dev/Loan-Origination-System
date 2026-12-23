package com.los.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public class Requests {
 public record Register(@NotBlank String name,@Email @NotBlank String email,@Size(min=8) String password){}
 public record Login(@Email @NotBlank String email,@NotBlank String password){}
 public record NewLoan(@NotBlank String loanType,@NotNull @DecimalMin("1000.00") BigDecimal amount,
 @NotNull @DecimalMin("1.00") BigDecimal monthlyIncome,
 @NotNull @Min(1) @Max(360) Integer tenureMonths){}
 public record Decision(@NotNull Boolean approved,String reason){}
}