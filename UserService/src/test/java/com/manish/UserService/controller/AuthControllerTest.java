package com.manish.UserService.controller;

import com.manish.UserService.entity.User;
import com.manish.UserService.repository.UserRepository;
import com.manish.UserService.utility.JwtUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthController authController;

    @Test
    void testRegisterSuccess() {
        User user = new User(null, "newuser", "password", null);

        when(userRepository.findByUsername("newuser")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password")).thenReturn("encoded");

        ResponseEntity<String> response = authController.register(user);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("User registered", response.getBody());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testRegisterDuplicateUser() {
        User user = new User(null, "existing", "password", null);

        when(userRepository.findByUsername("existing"))
                .thenReturn(Optional.of(user));

        ResponseEntity<String> response = authController.register(user);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("User already exists", response.getBody());
    }

    @Test
    void testLoginSuccess() {
        User user = new User(1L, "john", "encodedPassword", "USER");

        when(userRepository.findByUsername("john")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "encodedPassword")).thenReturn(true);
        when(jwtUtil.generateToken("john", "USER")).thenReturn("jwt-token");

        ResponseEntity<Map<String, String>> response = authController.login(
                new User(null, "john", "password", null));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Assertions.assertNotNull(response.getBody());
        assertEquals("jwt-token", response.getBody().get("token"));
    }

    @Test
    void testLoginInvalidPassword() {
        User user = new User(1L, "john", "encodedPassword", "USER");

        when(userRepository.findByUsername("john")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "encodedPassword")).thenReturn(false);

        ResponseEntity<Map<String, String>> response = authController.login(
                new User(null, "john", "wrong", null));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Assertions.assertNotNull(response.getBody());
        assertEquals("Invalid credentials", response.getBody().get("error"));
    }
}
