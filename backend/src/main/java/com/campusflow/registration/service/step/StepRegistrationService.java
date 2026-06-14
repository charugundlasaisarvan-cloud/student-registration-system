package com.campusflow.registration.service.step;

import com.campusflow.registration.dto.step.*;
import com.campusflow.registration.model.Role;
import com.campusflow.registration.model.User;
import com.campusflow.registration.model.step.Credential;
import com.campusflow.registration.model.step.Profile;
import com.campusflow.registration.model.mongo.RegistrationSession;
import com.campusflow.registration.model.mongo.StepLog;
import com.campusflow.registration.model.mongo.HelpEmbedding;
import com.campusflow.registration.repository.UserRepository;
import com.campusflow.registration.repository.step.CredentialRepository;
import com.campusflow.registration.repository.step.ProfileRepository;
import com.campusflow.registration.repository.mongo.RegistrationSessionRepository;
import com.campusflow.registration.repository.mongo.StepLogRepository;
import com.campusflow.registration.repository.mongo.HelpEmbeddingRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class StepRegistrationService {

    private final UserRepository userRepository;
    private final CredentialRepository credentialRepository;
    private final ProfileRepository profileRepository;
    private final RegistrationSessionRepository sessionRepository;
    private final StepLogRepository stepLogRepository;
    private final HelpEmbeddingRepository helpEmbeddingRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.taskservices.url}")
    private String taskServicesUrl;

    public StepRegistrationService(UserRepository userRepository,
                                   CredentialRepository credentialRepository,
                                   ProfileRepository profileRepository,
                                   RegistrationSessionRepository sessionRepository,
                                   StepLogRepository stepLogRepository,
                                   HelpEmbeddingRepository helpEmbeddingRepository,
                                   PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.credentialRepository = credentialRepository;
        this.profileRepository = profileRepository;
        this.sessionRepository = sessionRepository;
        this.stepLogRepository = stepLogRepository;
        this.helpEmbeddingRepository = helpEmbeddingRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private RegistrationSession getOrCreateSession(String sessionId) {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            RegistrationSession session = new RegistrationSession();
            session.setSessionId(UUID.randomUUID().toString());
            return sessionRepository.save(session);
        }
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Registration session not found"));
    }

    private void logStep(String sessionId, int step, String action, String message) {
        StepLog log = new StepLog();
        log.setSessionId(sessionId);
        log.setStep(step);
        log.setAction(action);
        log.setMessage(message);
        stepLogRepository.save(log);
    }

    public RegistrationSession saveStep1(String sessionId, Step1Request request) {
        RegistrationSession session = getOrCreateSession(sessionId);
        
        session.getStepData().put("phone", request.getPhone());
        session.getStepData().put("dateOfBirth", request.getDateOfBirth());
        session.getStepData().put("gender", request.getGender());
        session.getStepData().put("addressLine", request.getAddressLine());
        
        session.setCurrentStep(2);
        session.setUpdatedAt(LocalDateTime.now());
        
        RegistrationSession saved = sessionRepository.save(session);
        logStep(saved.getSessionId(), 1, "VALIDATE_SUCCESS", "Step 1 personal details updated successfully");
        return saved;
    }

    public RegistrationSession saveStep2(String sessionId, Step2Request request) {
        RegistrationSession session = getOrCreateSession(sessionId);
        
        session.getStepData().put("courseName", request.getCourseName());
        session.getStepData().put("departmentName", request.getDepartmentName());
        session.getStepData().put("semester", request.getSemester());
        session.getStepData().put("enrollmentYear", request.getEnrollmentYear());
        
        session.setCurrentStep(3);
        session.setUpdatedAt(LocalDateTime.now());
        
        RegistrationSession saved = sessionRepository.save(session);
        logStep(saved.getSessionId(), 2, "VALIDATE_SUCCESS", "Step 2 academic details updated successfully");
        return saved;
    }

    public RegistrationSession saveStep3(String sessionId, Step3Request request) {
        RegistrationSession session = getOrCreateSession(sessionId);
        
        session.getStepData().put("city", request.getCity());
        session.getStepData().put("state", request.getState());
        session.getStepData().put("postalCode", request.getPostalCode());
        session.getStepData().put("guardianName", request.getGuardianName());
        
        session.setCurrentStep(4);
        session.setUpdatedAt(LocalDateTime.now());
        
        RegistrationSession saved = sessionRepository.save(session);
        logStep(saved.getSessionId(), 3, "VALIDATE_SUCCESS", "Step 3 contact details updated successfully");
        return saved;
    }

    public RegistrationSession saveStep4(String sessionId, Step4Request request) {
        RegistrationSession session = getOrCreateSession(sessionId);
        
        // Check email uniqueness before saving progress
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email) || credentialRepository.existsByEmailIgnoreCase(email)) {
            logStep(session.getSessionId(), 4, "VALIDATE_FAILED", "Email already registered: " + email);
            throw new ResponseStatusException(BAD_REQUEST, "Email already registered");
        }

        session.getStepData().put("previousQualification", request.getPreviousQualification());
        session.getStepData().put("statementOfPurpose", request.getStatementOfPurpose());
        session.getStepData().put("fullName", request.getFullName());
        session.getStepData().put("email", email);
        session.getStepData().put("password", request.getPassword()); // in-session plaintext password before submit
        
        session.setUpdatedAt(LocalDateTime.now());
        
        RegistrationSession saved = sessionRepository.save(session);
        logStep(saved.getSessionId(), 4, "VALIDATE_SUCCESS", "Step 4 account details validated and draft saved");
        return saved;
    }

    @Transactional
    public void submitSession(String sessionId) {
        RegistrationSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Registration session not found"));

        if ("COMPLETED".equals(session.getStatus())) {
            throw new ResponseStatusException(BAD_REQUEST, "Registration session is already completed");
        }

        Map<String, Object> data = session.getStepData();
        
        // Ensure all required fields exist
        String[] requiredKeys = {
            "phone", "dateOfBirth", "gender", "addressLine",
            "courseName", "departmentName", "semester", "enrollmentYear",
            "city", "state", "postalCode", "guardianName",
            "previousQualification", "statementOfPurpose", "fullName", "email", "password"
        };

        for (String key : requiredKeys) {
            if (!data.containsKey(key) || data.get(key) == null) {
                logStep(sessionId, 4, "SUBMIT_FAILED", "Missing step data for submit: " + key);
                throw new ResponseStatusException(BAD_REQUEST, "Cannot submit. Session is missing required data: " + key);
            }
        }

        String email = ((String) data.get("email")).trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email) || credentialRepository.existsByEmailIgnoreCase(email)) {
            logStep(sessionId, 4, "SUBMIT_FAILED", "Email check failed at submission time: " + email);
            throw new ResponseStatusException(BAD_REQUEST, "Email already registered");
        }

        try {
            // 1. Create SQL User
            User user = new User();
            user.setFullName((String) data.get("fullName"));
            user.setEmail(email);
            user.setPasswordHash(passwordEncoder.encode((String) data.get("password")));
            user.setRole(Role.STUDENT);
            user = userRepository.save(user);

            // 2. Create SQL Credential
            Credential credential = new Credential();
            credential.setUser(user);
            credential.setEmail(email);
            credential.setPasswordHash(user.getPasswordHash());
            credentialRepository.save(credential);

            // 3. Create SQL Profile
            Profile profile = new Profile();
            profile.setUser(user);
            profile.setPhone((String) data.get("phone"));
            profile.setDateOfBirth(LocalDate.parse((String) data.get("dateOfBirth")));
            profile.setGender((String) data.get("gender"));
            profile.setAddressLine((String) data.get("addressLine"));
            profile.setCity((String) data.get("city"));
            profile.setState((String) data.get("state"));
            profile.setPostalCode((String) data.get("postalCode"));
            profile.setGuardianName((String) data.get("guardianName"));
            profileRepository.save(profile);

            // 4. Update MongoDB Session
            session.setStatus("COMPLETED");
            session.setUpdatedAt(LocalDateTime.now());
            sessionRepository.save(session);

            logStep(sessionId, 4, "SUBMIT_SUCCESS", "Application submitted and SQL tables populated successfully");

        } catch (Exception e) {
            logStep(sessionId, 4, "SUBMIT_FAILED", "Transaction failed: " + e.getMessage());
            throw new ResponseStatusException(BAD_REQUEST, "Registration transaction failed: " + e.getMessage());
        }
    }

    public List<HelpSearchResponse> searchHelp(String query) {
        List<Double> queryVector = getQueryVector(query);
        List<HelpEmbedding> allEmbeddings = helpEmbeddingRepository.findAll();
        List<HelpSearchResponse> results = new ArrayList<>();

        if (queryVector != null) {
            for (HelpEmbedding emb : allEmbeddings) {
                double similarity = cosineSimilarity(queryVector, emb.getVector());
                if (similarity > 0.10) {
                    results.add(new HelpSearchResponse(emb.getQuestion(), emb.getAnswer(), similarity));
                }
            }
        } else {
            // Keyword fallback
            String lowerQuery = query.toLowerCase();
            for (HelpEmbedding emb : allEmbeddings) {
                double score = 0.0;
                String lowerQ = emb.getQuestion().toLowerCase();
                String[] words = lowerQuery.split("\\s+");
                int matchCount = 0;
                for (String word : words) {
                    if (word.length() > 2 && lowerQ.contains(word)) {
                        matchCount++;
                    }
                }
                if (matchCount > 0) {
                    score = (double) matchCount / words.length;
                    results.add(new HelpSearchResponse(emb.getQuestion(), emb.getAnswer(), score));
                }
            }
        }

        results.sort((a, b) -> Double.compare(b.getSimilarity(), a.getSimilarity()));
        
        return results.subList(0, Math.min(results.size(), 5));
    }

    private List<Double> getQueryVector(String text) {
        try {
            String url = taskServicesUrl + "/task/vector";
            String body = "{\"text\":\"" + text.replace("\"", "\\\"") + "\"}";
            
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                String respBody = response.body();
                int startIndex = respBody.indexOf("[");
                int endIndex = respBody.indexOf("]");
                if (startIndex != -1 && endIndex != -1) {
                    String arrayStr = respBody.substring(startIndex + 1, endIndex);
                    String[] tokens = arrayStr.split(",");
                    List<Double> vector = new ArrayList<>();
                    for (String t : tokens) {
                        vector.add(Double.parseDouble(t.trim()));
                    }
                    return vector;
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch vector embedding: " + e.getMessage());
        }
        return null;
    }

    private double cosineSimilarity(List<Double> vec1, List<Double> vec2) {
        if (vec1 == null || vec2 == null || vec1.size() != vec2.size() || vec1.isEmpty()) {
            return 0;
        }
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (int i = 0; i < vec1.size(); i++) {
            dotProduct += vec1.get(i) * vec2.get(i);
            normA += Math.pow(vec1.get(i), 2);
            normB += Math.pow(vec2.get(i), 2);
        }
        if (normA == 0.0 || normB == 0.0) {
            return 0.0;
        }
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
