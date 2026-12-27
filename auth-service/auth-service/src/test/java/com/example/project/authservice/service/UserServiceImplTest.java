package com.example.project.authservice.service;

import com.example.project.authservice.config.JwtUtil;
import com.example.project.authservice.dao.UserDAO;
import com.example.project.authservice.dto.LoginRequest;
import com.example.project.authservice.dto.RegisterRequest;
import com.example.project.authservice.entity.UserEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserDAO userDAO;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void registerHashesPasswordAndIgnoresRequestedRole() {
        RegisterRequest request = new RegisterRequest("alex", "Password123", "ROLE_ADMIN");
        when(userDAO.findByUsername("alex")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Password123")).thenReturn("$2a$hashed-value");
        when(userDAO.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = userService.register(request);

        ArgumentCaptor<UserEntity> userCaptor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userDAO).save(userCaptor.capture());
        assertEquals("$2a$hashed-value", userCaptor.getValue().getPassword());
        assertEquals("ROLE_USER", userCaptor.getValue().getRole());
        assertEquals("alex", response.getUsername());
        assertEquals("ROLE_USER", response.getRole());
    }

    @Test
    void loginChecksBcryptHashBeforeIssuingToken() {
        UserEntity user = new UserEntity(7L, "alex", "$2a$stored-hash", "ROLE_USER");
        when(userDAO.findByUsername("alex")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Password123", "$2a$stored-hash")).thenReturn(true);
        when(jwtUtil.generateToken("alex")).thenReturn("signed-token");

        var response = userService.login(new LoginRequest("alex", "Password123"));

        assertEquals("signed-token", response.getToken());
        verify(jwtUtil).generateToken("alex");
    }

    @Test
    void loginRejectsIncorrectPasswordWithoutIssuingToken() {
        UserEntity user = new UserEntity(7L, "alex", "$2a$stored-hash", "ROLE_USER");
        when(userDAO.findByUsername("alex")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "$2a$stored-hash")).thenReturn(false);

        assertThrows(ResponseStatusException.class,
                () -> userService.login(new LoginRequest("alex", "wrong")));
        verify(jwtUtil, never()).generateToken(any());
    }
}