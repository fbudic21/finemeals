package edu.unizg.foi.diplomski.fbudic21.finemeals.config.local;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.User;
import edu.unizg.foi.diplomski.fbudic21.finemeals.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("localFbudic")
@RequiredArgsConstructor
public class LocalDevUserSeeder implements ApplicationRunner {

    @Value("${local.dev-username}")
    private String devUsername;

    @Value("${local.dev-password}")
    private String devPassword;

    @Value("${local.dev-email}")
    private String devEmail;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(@NonNull ApplicationArguments args) {
        if (userRepository.findUserByUsername(devUsername).isPresent()) {
            log.info("LocalDevUserSeeder.run, Dev user '{}' already exists, skipping seed", devUsername);
            return;
        }

        User user = new User();
        user.setUsername(devUsername);
        user.setFirstName("Filip");
        user.setLastName("Budić");
        user.setEmail(devEmail);
        user.setPassword(passwordEncoder.encode(devPassword));
        user.setActive(true);

        userRepository.save(user);
        log.info("LocalDevUserSeeder.run, Dev user '{}' seeded successfully", devUsername);
    }
}
