package com.finance.FinanceApp.service;

import com.finance.FinanceApp.model.User;
import com.finance.FinanceApp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository repository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public boolean createUser(User user) {
        if (repository.existsByEmail(user.getEmail())) {
            return false; // User already exists
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        repository.save(user);
        return true; // User created successfully
    }

    public User updateUser(Long id, User updatedUser) {
        return repository.findById(id).map(user -> {
            user.setName(updatedUser.getName());
            user.setEmail(updatedUser.getEmail());
            user.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
            user.setRole(updatedUser.getRole());
            user.setStatus(updatedUser.getStatus());
            return repository.save(user);
        }).orElse(null); // User not found
    }

    public boolean updateUserStatus(Long id, com.finance.FinanceApp.enums.Status status) {
        return repository.findById(id).map(user -> {
            user.setStatus(status);
            repository.save(user);
            return true;
        }).orElse(false);
    }

    public User assignRole(Long id, com.finance.FinanceApp.enums.Role role) {
        return repository.findById(id).map(user -> {
            user.setRole(role);
            return repository.save(user);
        }).orElse(null); // User not found
    }

    public List<User> getAllUsers() {
        return repository.findAll();
    }

    public User findByEmail(String email) {
        return repository.findByEmail(email);
    }

}
