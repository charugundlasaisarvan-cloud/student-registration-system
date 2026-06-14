package com.campusflow.registration.repository.step;

import com.campusflow.registration.model.step.Credential;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CredentialRepository extends JpaRepository<Credential, Long> {
    Optional<Credential> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
}
