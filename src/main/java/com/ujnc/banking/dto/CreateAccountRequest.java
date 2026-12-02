package com.ujnc.banking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record CreateAccountRequest(
        @NotBlank @Size(max = 120) String customerName,
        @NotNull @DecimalMin("0.00") BigDecimal openingBalance,
        @NotBlank @Pattern(regexp = "[A-Z]{3}", message = "Currency must be a 3-letter uppercase code")
        String currency
) {}
