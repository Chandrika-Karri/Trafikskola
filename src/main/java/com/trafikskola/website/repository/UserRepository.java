package com.trafikskola.website.repository;

import com.trafikskola.website.model.Role;
import com.trafikskola.website.model.User;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByResetPasswordToken(String token);

    List<User> findByRole(Role role);
    Optional<User> findByIdAndRole(Long id, Role role);
}
