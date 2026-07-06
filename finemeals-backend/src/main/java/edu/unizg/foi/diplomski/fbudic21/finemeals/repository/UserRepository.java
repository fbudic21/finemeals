package edu.unizg.foi.diplomski.fbudic21.finemeals.repository;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.User;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<@NonNull User, @NonNull Long> {
    boolean existsByUsername(String username);

    boolean existsUserByEmail(String email);

    Optional<User> findUserByUsername(String username);

    Optional<User> findUserByEmail(String email);

    List<User> findByActiveFalseAndDeactivationTstampBefore(LocalDateTime cutoff);
}
