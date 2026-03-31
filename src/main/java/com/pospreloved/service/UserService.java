package com.pospreloved.service;

import com.pospreloved.entity.Role;
import com.pospreloved.entity.User;

import java.util.Optional;

public interface UserService {
    Optional<User> findByUsername(String username);
    User createUser(String username, String rawPassword, String name, Role role);
    long count();
}
