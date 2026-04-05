package com.finance.FinanceApp.service;

import com.finance.FinanceApp.enums.Role;
import com.finance.FinanceApp.enums.Status;
import com.finance.FinanceApp.model.User;
import com.finance.FinanceApp.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User createSampleUser() {
        User user = new User();
        user.setId(1L);
        user.setName("John Doe");
        user.setEmail("john@example.com");
        user.setPassword("password123");
        user.setRole(Role.VIEWER);
        user.setStatus(Status.ACTIVE);
        user.setCreatedAt(new Date());
        return user;
    }

    @Test
    void createUser_shouldHashPasswordAndSave() {
        User user = createSampleUser();
        when(repository.existsByEmail(user.getEmail())).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("$2a$10$hashedpassword");
        when(repository.save(any(User.class))).thenReturn(user);

        boolean result = userService.createUser(user);

        assertTrue(result);
        verify(passwordEncoder, times(1)).encode("password123");
        verify(repository, times(1)).save(user);
    }

    @Test
    void createUser_shouldReturnFalseWhenEmailExists() {
        User user = createSampleUser();
        when(repository.existsByEmail(user.getEmail())).thenReturn(true);

        boolean result = userService.createUser(user);

        assertFalse(result);
        verify(repository, never()).save(any());
    }

    @Test
    void updateUserStatus_shouldActivateUser() {
        User user = createSampleUser();
        user.setStatus(Status.INACTIVE);
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        when(repository.save(any(User.class))).thenReturn(user);

        boolean result = userService.updateUserStatus(1L, Status.ACTIVE);

        assertTrue(result);
        assertEquals(Status.ACTIVE, user.getStatus());
    }

    @Test
    void updateUserStatus_shouldDeactivateUser() {
        User user = createSampleUser();
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        when(repository.save(any(User.class))).thenReturn(user);

        boolean result = userService.updateUserStatus(1L, Status.INACTIVE);

        assertTrue(result);
        assertEquals(Status.INACTIVE, user.getStatus());
    }

    @Test
    void updateUserStatus_shouldReturnFalseWhenNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        boolean result = userService.updateUserStatus(99L, Status.INACTIVE);

        assertFalse(result);
    }

    @Test
    void assignRole_shouldUpdateRole() {
        User user = createSampleUser();
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        when(repository.save(any(User.class))).thenReturn(user);

        User result = userService.assignRole(1L, Role.ADMIN);

        assertNotNull(result);
        assertEquals(Role.ADMIN, result.getRole());
    }

    @Test
    void assignRole_shouldReturnNullWhenNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        User result = userService.assignRole(99L, Role.ADMIN);

        assertNull(result);
    }

    @Test
    void getAllUsers_shouldReturnAllUsers() {
        List<User> users = List.of(createSampleUser());
        when(repository.findAll()).thenReturn(users);

        List<User> result = userService.getAllUsers();

        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
    }

    @Test
    void findByEmail_shouldReturnUser() {
        User user = createSampleUser();
        when(repository.findByEmail("john@example.com")).thenReturn(user);

        User result = userService.findByEmail("john@example.com");

        assertNotNull(result);
        assertEquals("john@example.com", result.getEmail());
    }
}
