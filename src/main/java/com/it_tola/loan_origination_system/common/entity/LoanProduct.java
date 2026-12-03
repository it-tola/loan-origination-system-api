package com.it_tola.loan_origination_system.common.entity;

import com.it_tola.loan_origination_system.common.enums.AmortizationType;
import com.it_tola.loan_origination_system.common.enums.InterestMethod;
import com.it_tola.loan_origination_system.common.enums.ProductStatus;
import com.it_tola.loan_origination_system.common.enums.RepaymentFrequency;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
@Document("loan_products")
public class LoanProduct extends BaseAuditEntity {

    @Id
    private UUID id;

    private String code;
    private String name;
    private String description;

    @Builder.Default
    private ProductStatus status = ProductStatus.DRAFT;

    @Builder.Default
    private String currency = "USD";

    // ---- Amount ----
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal minAmount;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal maxAmount;

    // ---- Interest ----
    private InterestMethod interestMethod;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal minAnnualRate;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal maxAnnualRate;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal defaultAnnualRate;

    // ---- Tenor & repayment ----
    private Integer minTenorMonths;
    private Integer maxTenorMonths;
    private Integer gracePeriodMonths;
    private List<RepaymentFrequency> allowedFrequencies;
    private AmortizationType amortizationType;

    // ---- Fees & penalties ----
    private List<FeeConfig> fees;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal latePenaltyRate;
    private Integer penaltyGraceDays;

    private Boolean earlyRepaymentAllowed;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal earlyRepaymentFeeRate;

    // ---- Eligibility ----
    private Eligibility eligibility;
    private Boolean collateralRequired;
    private List<String> requiredDocuments;

    // ---- Lifecycle ----
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;

    @Version
    private Long version;
}