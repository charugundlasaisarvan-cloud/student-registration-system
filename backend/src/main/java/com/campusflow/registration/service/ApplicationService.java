package com.campusflow.registration.service;

import com.campusflow.registration.dto.ApplicationRequest;
import com.campusflow.registration.dto.ApplicationResponse;
import com.campusflow.registration.model.ApplicationStatus;
import com.campusflow.registration.model.RegistrationApplication;
import com.campusflow.registration.model.StudentProfile;
import com.campusflow.registration.model.User;
import com.campusflow.registration.repository.RegistrationApplicationRepository;
import com.campusflow.registration.repository.StudentProfileRepository;
import com.campusflow.registration.repository.UserRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class ApplicationService {

    private final RegistrationApplicationRepository applicationRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final UserRepository userRepository;

    public ApplicationService(RegistrationApplicationRepository applicationRepository,
                              StudentProfileRepository studentProfileRepository,
                              UserRepository userRepository) {
        this.applicationRepository = applicationRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.userRepository = userRepository;
    }

    public ApplicationResponse create(ApplicationRequest request, Authentication authentication) {
        User user = findCurrentUser(authentication);

        StudentProfile profile = studentProfileRepository.findByUser(user).orElseGet(StudentProfile::new);
        profile.setUser(user);
        profile.setPhone(request.getPhone());
        profile.setDateOfBirth(LocalDate.parse(request.getDateOfBirth()));
        profile.setGender(request.getGender());
        profile.setAddressLine(request.getAddressLine());
        profile.setCity(request.getCity());
        profile.setState(request.getState());
        profile.setPostalCode(request.getPostalCode());
        profile.setGuardianName(request.getGuardianName());
        studentProfileRepository.save(profile);

        RegistrationApplication application = new RegistrationApplication();
        application.setUser(user);
        application.setCourseName(request.getCourseName());
        application.setDepartmentName(request.getDepartmentName());
        application.setSemester(request.getSemester());
        application.setEnrollmentYear(request.getEnrollmentYear());
        application.setPreviousQualification(request.getPreviousQualification());
        application.setStatementOfPurpose(request.getStatementOfPurpose());
        application.setStatus(ApplicationStatus.PENDING);

        return map(applicationRepository.save(application));
    }

    public List<ApplicationResponse> list(Authentication authentication) {
        User user = findCurrentUser(authentication);
        boolean isAdmin = authentication.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

        List<RegistrationApplication> applications = isAdmin
            ? applicationRepository.findAllByOrderBySubmittedAtDesc()
            : applicationRepository.findByUserOrderBySubmittedAtDesc(user);

        return applications.stream().map(this::map).toList();
    }

    public ApplicationResponse updateStatus(Long id, String status, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin) {
            throw new ResponseStatusException(BAD_REQUEST, "Only admin can update status");
        }

        RegistrationApplication application = applicationRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Application not found"));

        application.setStatus(ApplicationStatus.valueOf(status.toUpperCase()));
        application.setReviewedAt(LocalDateTime.now());
        return map(applicationRepository.save(application));
    }

    public void delete(Long id, Authentication authentication) {
        User user = findCurrentUser(authentication);
        RegistrationApplication application = applicationRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Application not found"));

        boolean isAdmin = authentication.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin && !application.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(BAD_REQUEST, "You cannot delete another user's application");
        }

        applicationRepository.delete(application);
    }

    private User findCurrentUser(Authentication authentication) {
        return userRepository.findByEmailIgnoreCase(authentication.getName())
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Authenticated user not found"));
    }

    private ApplicationResponse map(RegistrationApplication application) {
        ApplicationResponse response = new ApplicationResponse();
        response.setId(application.getId());
        response.setFullName(application.getUser().getFullName());
        response.setEmail(application.getUser().getEmail());
        response.setCourseName(application.getCourseName());
        response.setDepartmentName(application.getDepartmentName());
        response.setSemester(application.getSemester());
        response.setEnrollmentYear(application.getEnrollmentYear());
        response.setStatus(application.getStatus().name());
        response.setSubmittedAt(application.getSubmittedAt());
        return response;
    }
}
