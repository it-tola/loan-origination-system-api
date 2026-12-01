package com.it_tola.loan_origination_system.config;

import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.resource.ClassLoaderResourceAccessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

@Slf4j
@Configuration
public class LiquibaseMongoConfig {

    @Value("${spring.mongodb.uri}")
    private String mongoUri;

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @ConditionalOnProperty(prefix = "los.migration", name = "enabled", havingValue = "true")
    public ApplicationRunner liquibaseMongoRunner() {
        return args -> {
            log.info("Running Liquibase MongoDB migrations...");
            ClassLoaderResourceAccessor resourceAccessor = new ClassLoaderResourceAccessor();
            try (Database database = DatabaseFactory.getInstance()
                    .openDatabase(mongoUri, null, null, null, resourceAccessor);
                 Liquibase liquibase = new Liquibase("db/changelog/db.changelog-master.yaml", resourceAccessor, database)) {
                liquibase.update("");
            }
            log.info("Liquibase MongoDB migrations completed.");
        };
    }
}
