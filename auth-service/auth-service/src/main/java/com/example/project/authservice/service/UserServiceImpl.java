package com.example.project.authservice.service;

import com.example.project.authservice.config.JwtUtil;
import com.example.project.authservice.dao.UserDAO;
import com.example.project.authservice.dto.LoginRequest;
import com.example.project.authservice.dto.LoginResponse;
import com.example.project.authservice.dto.RegisterRequest;
import com.example.project.authservice.dto.UserResponse;
import com.example.project.authservice.entity.UserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserDAO userDAO;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public LoginResponse login(LoginRequest request) {
        UserEntity user = userDAO.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid username or password"));

        if (user.getPassword() == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }

        return new LoginResponse(jwtUtil.generateToken(user.getUsername()));
    }

    @Override
    public UserResponse register(RegisterRequest request) {
        if (userDAO.findByUsername(request.getUsername()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }

        UserEntity user = new UserEntity();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("ROLE_USER");
        return toUserResponse(userDAO.save(user));
    }

    @Override
    public UserResponse getUser(long id) {
        UserEntity user = userDAO.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return toUserResponse(user);
    }

    @Override
    public List<UserResponse> getAllUsers() {
        return userDAO.findAll().stream().map(this::toUserResponse).toList();
    }

    @Override
    public void deleteUser(long id) {
        userDAO.deleteById(id);
    }

    @Override
    public UserResponse updateUser(long id, RegisterRequest request) {
        UserEntity user = userDAO.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        userDAO.findByUsername(request.getUsername()).ifPresent(existingUser -> {
            if (!Objects.equals(existingUser.getId(), user.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
            }
        });

        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        // Keep the current role; RegisterRequest.role is never trusted for role changes.
        return toUserResponse(userDAO.save(user));
    }

    private UserResponse toUserResponse(UserEntity user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getRole());
    }
}