package com.example.project.authservice.service;

import com.example.project.authservice.dto.LoginRequest;
import com.example.project.authservice.dto.LoginResponse;
import com.example.project.authservice.dto.RegisterRequest;
import com.example.project.authservice.dto.UserResponse;

import java.util.List;

public interface UserService {

    LoginResponse login(LoginRequest request);

    UserResponse register(RegisterRequest request);

    UserResponse getUser(long id);

    List<UserResponse> getAllUsers();

    void deleteUser(long id);

    UserResponse updateUser(long id, RegisterRequest request);
}