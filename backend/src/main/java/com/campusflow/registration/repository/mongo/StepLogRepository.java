package com.campusflow.registration.repository.mongo;

import com.campusflow.registration.model.mongo.StepLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface StepLogRepository extends MongoRepository<StepLog, String> {
    List<StepLog> findBySessionIdOrderByTimestampDesc(String sessionId);
}
