package com.homeservices.user.repository;

import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;

@Component
public class DataSeeder {

    private final UserRepository userRepository;

    public DataSeeder(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostConstruct
    public void seed() {
        userRepository.seedAdmin("admin", "admin123");
    }
}