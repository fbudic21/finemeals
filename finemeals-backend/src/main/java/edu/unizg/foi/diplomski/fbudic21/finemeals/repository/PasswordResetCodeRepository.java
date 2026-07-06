package edu.unizg.foi.diplomski.fbudic21.finemeals.repository;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.PasswordResetCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PasswordResetCodeRepository extends JpaRepository<PasswordResetCode, Long> {

    @Query(value = """
            select prc.*
            from password_reset_code prc
            join users u on prc.user_id = u.id
            where u.email = :email
            and prc.used = false
            and prc.expires_at > now()
            order by prc.tstamp desc
            limit 1
            """, nativeQuery = true)
    Optional<PasswordResetCode> findActiveResetCodeByUserId(@Param("email") String email);
}
