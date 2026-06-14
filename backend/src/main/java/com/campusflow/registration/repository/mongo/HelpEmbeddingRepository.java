package com.campusflow.registration.repository.mongo;

import com.campusflow.registration.model.mongo.HelpEmbedding;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HelpEmbeddingRepository extends MongoRepository<HelpEmbedding, String> {
}
