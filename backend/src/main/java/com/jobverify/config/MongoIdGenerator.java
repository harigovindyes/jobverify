package com.jobverify.config;

import com.jobverify.entity.LongIdDocument;
import com.jobverify.entity.MongoSequence;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import static org.springframework.data.mongodb.core.query.Criteria.where;

@Component
public class MongoIdGenerator {

    private final MongoTemplate mongoTemplate;

    public MongoIdGenerator(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public <T extends LongIdDocument> T assignId(T document) {
        if (document.getId() == null) {
            document.initializeForInsert();
            String collection = mongoTemplate.getCollectionName(document.getClass());
            MongoSequence sequence = mongoTemplate.findAndModify(
                    Query.query(where("_id").is(collection)),
                    new Update().inc("value", 1),
                    FindAndModifyOptions.options().returnNew(true).upsert(true),
                    MongoSequence.class);
            if (sequence == null) {
                throw new IllegalStateException("Unable to generate an ID for MongoDB collection " + collection);
            }
            document.setId(sequence.getValue());
        }
        return document;
    }
}
