package com.it_tola.loan_origination_system.config;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
@Order
public class LoanProductIdMigrationRunner implements ApplicationRunner {
    private final MongoTemplate mongoTemplate;

    @Override
    public void run(ApplicationArguments args) {
        MongoCollection<Document> collection =
                mongoTemplate.getCollection("loan_products");

        mongoTemplate.executeCommand(new Document("collMod", "loan_products")
                .append("validator", new Document("$jsonSchema", new Document()
                        .append("bsonType", "object")
                        .append("required", List.of("code", "name"))
                        .append("properties", new Document()
                                .append("code", new Document("bsonType", "string"))
                                .append("name", new Document("bsonType", "string")))))
                .append("validationLevel", "strict")
                .append("validationAction", "error"));

        List<Document> legacyDocuments = new ArrayList<>();
        collection.find(Filters.type("_id", "objectId"))
                .into(legacyDocuments);

        for (Document legacy : legacyDocuments) {
            ObjectId oldId = legacy.getObjectId("_id");
            UUID newId = UUID.randomUUID();
            legacy.put("_id", newId);

            collection.deleteOne(new Document("_id", oldId));
            mongoTemplate.insert(legacy, "loan_products");
        }

        if (!legacyDocuments.isEmpty()) {
            log.info("Migrated {} loan product ObjectId identifiers to UUID",
                    legacyDocuments.size());
        }
    }
}
