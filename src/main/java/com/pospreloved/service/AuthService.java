package com.pospreloved.service;

import com.pospreloved.entity.User;

import java.util.Optional;

public interface AuthService {
    Optional<User> login(String username, String rawPassword);
}
