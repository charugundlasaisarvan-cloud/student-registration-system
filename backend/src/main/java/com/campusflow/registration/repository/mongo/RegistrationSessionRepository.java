package com.campusflow.registration.repository.mongo;

import com.campusflow.registration.model.mongo.RegistrationSession;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RegistrationSessionRepository extends MongoRepository<RegistrationSession, String> {
}
