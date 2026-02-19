package com.credit.risk.config;

import com.credit.risk.model.User;
import com.credit.risk.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            User user = User.builder()
                    .fullName("Alice Test")
                    .email("alice@example.com")
                    .ssn("123-456-7890")
                    .build();
            userRepository.save(Objects.requireNonNull(user));
            System.out.println("DataInitializer: Created test user with ID: " + user.getId());
        }
    }
}
