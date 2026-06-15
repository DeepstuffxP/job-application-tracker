package com.tracker.job_tracker.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.tracker.job_tracker.Model.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>{
    Optional<User> findByEmail(String email);
}
