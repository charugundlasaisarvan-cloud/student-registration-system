package com.campusflow.registration.controller.step;

import com.campusflow.registration.dto.ApiMessage;
import com.campusflow.registration.dto.step.*;
import com.campusflow.registration.model.mongo.RegistrationSession;
import com.campusflow.registration.service.step.StepRegistrationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/registration")
public class StepRegistrationController {

    private final StepRegistrationService registrationService;

    public StepRegistrationController(StepRegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/step/1")
    public RegistrationSession saveStep1(@RequestParam(required = false) String sessionId,
                                         @Valid @RequestBody Step1Request request) {
        return registrationService.saveStep1(sessionId, request);
    }

    @PostMapping("/step/2")
    public RegistrationSession saveStep2(@RequestParam String sessionId,
                                         @Valid @RequestBody Step2Request request) {
        return registrationService.saveStep2(sessionId, request);
    }

    @PostMapping("/step/3")
    public RegistrationSession saveStep3(@RequestParam String sessionId,
                                         @Valid @RequestBody Step3Request request) {
        return registrationService.saveStep3(sessionId, request);
    }

    @PostMapping("/step/4")
    public RegistrationSession saveStep4(@RequestParam String sessionId,
                                         @Valid @RequestBody Step4Request request) {
        return registrationService.saveStep4(sessionId, request);
    }

    @PostMapping("/submit")
    public ApiMessage submitSession(@RequestParam String sessionId) {
        registrationService.submitSession(sessionId);
        return new ApiMessage("Registration completed and application submitted successfully!");
    }

    @GetMapping("/help/search")
    public List<HelpSearchResponse> searchHelp(@RequestParam String query) {
        return registrationService.searchHelp(query);
    }
}
