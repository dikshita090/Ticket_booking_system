package com.ticketbooking.system.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.ticketbooking.system.dto.LoginRequest;
import com.ticketbooking.system.dto.LoginResponse;
import com.ticketbooking.system.dto.UserRegistrationRequest;
import com.ticketbooking.system.dto.UserResponse;
import com.ticketbooking.system.entity.User;
import com.ticketbooking.system.exception.AuthenticationFailedException;
import com.ticketbooking.system.exception.BookingConflictException;
import com.ticketbooking.system.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("Ayush");
        user.setEmail("ayush@example.com");
        user.setPassword("encoded-password");
    }

    @Test
    void shouldRegisterUserSuccessfully() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setName("Ayush");
        request.setEmail("ayush@example.com");
        request.setPassword("secret123");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenReturn(user);

        UserResponse response = userService.registerUser(request);

        assertEquals(1L, response.getId());
        assertEquals("Ayush", response.getName());
        assertEquals("ayush@example.com", response.getEmail());
    }

    @Test
    void shouldThrowExceptionWhenRegisteringDuplicateEmail() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setName("Ayush");
        request.setEmail("ayush@example.com");
        request.setPassword("secret123");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThrows(BookingConflictException.class, () -> userService.registerUser(request));
    }

    @Test
    void shouldLoginUserSuccessfully() {
        LoginRequest request = new LoginRequest();
        request.setEmail("ayush@example.com");
        request.setPassword("secret123");

        when(userRepository.findByEmail(request.getEmail())).thenReturn(java.util.Optional.of(user));
        when(passwordEncoder.matches(request.getPassword(), user.getPassword())).thenReturn(true);

        LoginResponse response = userService.loginUser(request);

        assertEquals(1L, response.getUserId());
        assertEquals("Ayush", response.getName());
    }

    @Test
    void shouldThrowExceptionForInvalidLogin() {
        LoginRequest request = new LoginRequest();
        request.setEmail("ayush@example.com");
        request.setPassword("wrong-password");

        when(userRepository.findByEmail(request.getEmail())).thenReturn(java.util.Optional.of(user));
        when(passwordEncoder.matches(request.getPassword(), user.getPassword())).thenReturn(false);

        assertThrows(AuthenticationFailedException.class, () -> userService.loginUser(request));
    }
}
