package com.campusflow.registration.repository;

import com.campusflow.registration.model.RegistrationApplication;
import com.campusflow.registration.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistrationApplicationRepository extends JpaRepository<RegistrationApplication, Long> {
    List<RegistrationApplication> findByUserOrderBySubmittedAtDesc(User user);
    List<RegistrationApplication> findAllByOrderBySubmittedAtDesc();
}

