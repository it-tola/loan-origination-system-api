package com.it_tola.loan_origination_system.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "los.migration")
public class LosMigrationProperties {
    private boolean enabled = false;
}
