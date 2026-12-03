package com.it_tola.loan_origination_system.common.entity;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
@Document("loan_products")
public class LoanProduct extends BaseAuditEntity{

    @Id
    @Field(name = "loanProductId")
    private UUID id;

    @Field(name = "code")
    private String code;

    @Field(name = "name")
    private String name;

    @Field(name = "minAmount",value = "minAmount", targetType = FieldType.DECIMAL128)
    @DecimalMin(value = "0.0")
    private BigDecimal minAmount;

    @Field(name = "maxAmount",value = "maxAmount", targetType = FieldType.DECIMAL128)
    @DecimalMax(value = "999999999.99")
    private BigDecimal maxAmount;

    @Field(name = "anaualRate",targetType = FieldType.DECIMAL128)
    private BigDecimal annualRate;

    @Field("maxTenorMonths")
    private Integer maxTenorMonths;

    private Boolean active;

    private Long version;



}
