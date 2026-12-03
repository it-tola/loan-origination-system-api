package com.it_tola.loan_origination_system.config;

import com.it_tola.loan_origination_system.common.entity.Customer;
import com.it_tola.loan_origination_system.common.entity.LoanProduct;
import com.it_tola.loan_origination_system.common.entity.Permission;
import com.it_tola.loan_origination_system.common.entity.Role;
import com.it_tola.loan_origination_system.common.entity.User;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.core.mapping.event.BeforeConvertCallback;

import java.util.UUID;

@Configuration
@EnableMongoAuditing
public class MongoConfig {

    @Bean
    public BeforeConvertCallback<Customer> customerIdBeforeConvertCallback() {
        return (entity, collection) -> {
            if (entity.getId() == null) {
                entity.setId(UUID.randomUUID());
            }
            return entity;
        };
    }

    @Bean
    public BeforeConvertCallback<User> userIdBeforeConvertCallback() {
        return (entity, collection) -> {
            if (entity.getId() == null) {
                entity.setId(UUID.randomUUID());
            }
            return entity;
        };
    }

    @Bean
    public BeforeConvertCallback<Role> roleIdBeforeConvertCallback() {
        return (entity, collection) -> {
            if (entity.getId() == null) {
                entity.setId(UUID.randomUUID());
            }
            return entity;
        };
    }

    @Bean
    public BeforeConvertCallback<Permission> permissionIdBeforeConvertCallback() {
        return (entity, collection) -> {
            if (entity.getId() == null) {
                entity.setId(UUID.randomUUID());
            }
            return entity;
        };
    }

    @Bean
    public BeforeConvertCallback<LoanProduct> loanProductIdBeforeConvertCallback() {
        return (entity, collection) -> {
            if (entity.getId() == null) {
                entity.setId(UUID.randomUUID());
            }
            return entity;
        };
    }
}
