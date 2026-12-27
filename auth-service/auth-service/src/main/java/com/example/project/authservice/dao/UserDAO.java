package com.example.project.authservice.dao;

import com.example.project.authservice.entity.UserEntity;

import java.util.List;
import java.util.Optional;

public interface UserDAO {

    UserEntity save(UserEntity user);

    Optional<UserEntity> findByUsername(String username);

    Optional<UserEntity> findById(Long id);

    List<UserEntity> findAll();

    void deleteById(Long id);
}