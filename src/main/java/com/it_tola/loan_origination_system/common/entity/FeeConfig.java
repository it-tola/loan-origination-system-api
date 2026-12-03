package com.it_tola.loan_origination_system.common.entity;

import com.it_tola.loan_origination_system.common.enums.FeeCalcType;
import com.it_tola.loan_origination_system.common.enums.FeeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;

@Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public class FeeConfig {
        private FeeType type;
        private FeeCalcType calcType;

        @Field(targetType = FieldType.DECIMAL128)
        private BigDecimal value;
        private Boolean deductedUpfront;
    }