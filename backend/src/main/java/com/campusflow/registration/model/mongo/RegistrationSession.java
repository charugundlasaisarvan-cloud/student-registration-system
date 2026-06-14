package com.campusflow.registration.model.mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Document(collection = "registration_sessions")
public class RegistrationSession {

    @Id
    private String sessionId;

    @Field("current_step")
    private int currentStep = 1;

    @Field("status")
    private String status = "DRAFT"; // DRAFT, COMPLETED

    @Field("step_data")
    private Map<String, Object> stepData = new HashMap<>();

    @Field("updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public int getCurrentStep() {
        return currentStep;
    }

    public void setCurrentStep(int currentStep) {
        this.currentStep = currentStep;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Map<String, Object> getStepData() {
        return stepData;
    }

    public void setStepData(Map<String, Object> stepData) {
        this.stepData = stepData;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
