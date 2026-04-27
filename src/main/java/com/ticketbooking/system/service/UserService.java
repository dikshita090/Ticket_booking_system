package com.ticketbooking.system.service;

import com.ticketbooking.system.dto.LoginRequest;
import com.ticketbooking.system.dto.LoginResponse;
import com.ticketbooking.system.dto.UserRegistrationRequest;
import com.ticketbooking.system.dto.UserResponse;
import com.ticketbooking.system.entity.User;
import com.ticketbooking.system.exception.AuthenticationFailedException;
import com.ticketbooking.system.exception.BookingConflictException;
import com.ticketbooking.system.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse registerUser(UserRegistrationRequest request) {
        logger.info("Registering user with email {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BookingConflictException("A user with this email already exists");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);
        logger.info("User registered successfully with id {}", savedUser.getId());

        return new UserResponse(savedUser.getId(), savedUser.getName(), savedUser.getEmail());
    }

    public LoginResponse loginUser(LoginRequest request) {
        logger.info("Login attempt for email {}", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AuthenticationFailedException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AuthenticationFailedException("Invalid email or password");
        }

        logger.info("Login successful for user id {}", user.getId());
        return new LoginResponse(user.getId(), user.getName(), user.getEmail(),
                "Use the same email and password with HTTP Basic Authentication for secured ticket APIs.");
    }
}
