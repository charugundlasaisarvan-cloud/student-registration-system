package com.campusflow.registration.repository.step;

import com.campusflow.registration.model.User;
import com.campusflow.registration.model.step.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ProfileRepository extends JpaRepository<Profile, Long> {
    Optional<Profile> findByUser(User user);
}
