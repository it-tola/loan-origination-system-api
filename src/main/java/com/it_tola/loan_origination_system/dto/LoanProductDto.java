package com.it_tola.loan_origination_system.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.it_tola.loan_origination_system.common.enums.AmortizationType;
import com.it_tola.loan_origination_system.common.enums.InterestMethod;
import com.it_tola.loan_origination_system.common.enums.ProductStatus;
import com.it_tola.loan_origination_system.common.enums.RepaymentFrequency;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanProductDto {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private UUID id;

    @NotBlank
    @Size(max = 30)
    private String code;

    @NotBlank
    @Size(max = 150)
    private String name;

    @Size(max = 1000)
    private String description;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private ProductStatus status;

    @NotBlank
    @Pattern(regexp = "USD|KHR", message = "currency must be USD or KHR")
    private String currency;

    // ---- Amount ----
    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("999999999.99")
    private BigDecimal minAmount;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("999999999.99")
    private BigDecimal maxAmount;

    // ---- Interest ----
    @NotNull
    private InterestMethod interestMethod;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("100.0")
    private BigDecimal minAnnualRate;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("100.0")
    private BigDecimal maxAnnualRate;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("100.0")
    private BigDecimal defaultAnnualRate;

    // ---- Tenor & repayment ----
    @NotNull
    @Min(1)
    private Integer minTenorMonths;

    @NotNull
    @Min(1)
    private Integer maxTenorMonths;

    @Min(0)
    private Integer gracePeriodMonths;

    @NotEmpty
    private List<RepaymentFrequency> allowedFrequencies;

    @NotNull
    private AmortizationType amortizationType;

    // ---- Fees & penalties ----
    @Valid
    private List<FeeConfigDto> fees;

    @DecimalMin("0.0")
    @DecimalMax("100.0")
    private BigDecimal latePenaltyRate;

    @Min(0)
    private Integer penaltyGraceDays;

    private Boolean earlyRepaymentAllowed;

    @DecimalMin("0.0")
    @DecimalMax("100.0")
    private BigDecimal earlyRepaymentFeeRate;

    // ---- Eligibility ----
    @Valid
    private EligibilityDto eligibility;

    private Boolean collateralRequired;
    private List<String> requiredDocuments;

    // ---- Lifecycle ----
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long version;
}