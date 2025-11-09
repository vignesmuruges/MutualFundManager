package com.assessment.mutualfundmanager.user;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.assessment.mutualfundmanager.exception.MutualFundManagerException;
import com.assessment.mutualfundmanager.user.dto.UserRequest;
import com.assessment.mutualfundmanager.user.dto.UserResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;

    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks private UserService userService;

    private UserRequest validUserRequest;
    private User user;

    @BeforeEach
    void setUp() {
        validUserRequest =
                new UserRequest("First", "User", "test@example.com", "test.user", "Password@123");

        user =
                User.builder()
                        .id(1L)
                        .username("test.user")
                        .password("encodedPassword")
                        .firstName("First")
                        .lastName("User")
                        .email("test@example.com")
                        .isAdmin(false)
                        .isActive(true)
                        .build();
    }

    @Test
    void whenValidUserRequest_thenRegisterUserSuccessfully() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");

        User savedUser =
                User.builder()
                        .id(1L)
                        .username("test.user")
                        .password("encodedPassword")
                        .firstName("First")
                        .lastName("User")
                        .email("test@example.com")
                        .isAdmin(false)
                        .isActive(true)
                        .build();

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserResponse result = userService.registerUser(validUserRequest);

        assertNotNull(result);
        assertEquals("test.user", result.username());
        assertEquals("First", result.firstName());
        assertEquals("User", result.lastName());
        assertEquals("test@example.com", result.email());
        assertFalse(result.isAdmin());

        verify(userRepository, times(1)).findByUsername("test.user");
        verify(passwordEncoder, times(1)).encode("Password@123");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void whenUsernameAlreadyExists_thenThrowException() {
        when(userRepository.findByUsername("test.user")).thenReturn(Optional.of(user));

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> userService.registerUser(validUserRequest));

        assertEquals("Username already exists", exception.getMessage());

        verify(userRepository, times(1)).findByUsername("test.user");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void whenPasswordTooShort_thenThrowException() {
        UserRequest shortPasswordRequest =
                new UserRequest("First", "User", "test@example.com", "test.user", "Pass@1");

        when(userRepository.findByUsername("test.user")).thenReturn(Optional.empty());

        MutualFundManagerException exception =
                assertThrows(
                        MutualFundManagerException.class,
                        () -> userService.registerUser(shortPasswordRequest));

        assertEquals("Password must be at least 8 characters long", exception.getMessage());
        assertEquals("Password Validation Error", exception.getErrorType());

        verify(userRepository, times(1)).findByUsername("test.user");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void whenPasswordMissingSpecialCharacter_thenThrowException() {
        UserRequest noSpecialCharRequest =
                new UserRequest("First", "User", "test@example.com", "test.user", "Password123");

        when(userRepository.findByUsername("test.user")).thenReturn(Optional.empty());

        MutualFundManagerException exception =
                assertThrows(
                        MutualFundManagerException.class,
                        () -> userService.registerUser(noSpecialCharRequest));

        assertEquals(
                "Password must contain at least one special character (@, #, $, %)",
                exception.getMessage());
        assertEquals("Password Validation Error", exception.getErrorType());

        verify(userRepository, times(1)).findByUsername("test.user");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void whenGetUserByExistingUsername_thenReturnUserResponse() {
        when(userRepository.findByUsernameAndIsActiveTrue("test.user"))
                .thenReturn(Optional.of(user));

        UserResponse result = userService.getUserByUsername("test.user");

        assertNotNull(result);
        assertEquals("test.user", result.username());
        assertEquals("First", result.firstName());
        assertEquals("User", result.lastName());

        verify(userRepository, times(1)).findByUsernameAndIsActiveTrue("test.user");
    }

    @Test
    void whenGetUserByNonExistingUsername_thenThrowException() {
        when(userRepository.findByUsernameAndIsActiveTrue("nonexistent"))
                .thenReturn(Optional.empty());

        MutualFundManagerException exception =
                assertThrows(
                        MutualFundManagerException.class,
                        () -> userService.getUserByUsername("nonexistent"));

        assertEquals("User not found: nonexistent", exception.getMessage());

        verify(userRepository, times(1)).findByUsernameAndIsActiveTrue("nonexistent");
    }

    @Test
    void whenGetAllUsers_thenReturnAllUsers() {
        User user1 =
                User.builder()
                        .id(1L)
                        .username("test.user")
                        .firstName("First")
                        .lastName("User")
                        .email("test@example.com")
                        .isAdmin(false)
                        .isActive(true)
                        .build();

        User user2 =
                User.builder()
                        .id(2L)
                        .username("another.user")
                        .firstName("Another")
                        .lastName("User")
                        .email("another@example.com")
                        .isAdmin(true)
                        .isActive(true)
                        .build();

        when(userRepository.findAll()).thenReturn(Arrays.asList(user1, user2));

        List<UserResponse> result = userService.getAllUsers();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("test.user", result.get(0).username());
        assertEquals("another.user", result.get(1).username());

        verify(userRepository, times(1)).findAll();
    }

    @Test
    void whenGetAllUsersWithEmptyRepository_thenReturnEmptyList() {
        when(userRepository.findAll()).thenReturn(Arrays.asList());

        List<UserResponse> result = userService.getAllUsers();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(userRepository, times(1)).findAll();
    }

    @Test
    void whenDeleteExistingUser_thenSetIsActiveToFalse() {
        when(userRepository.findByUsernameAndIsActiveTrue("test.user"))
                .thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        userService.deleteUserByUsername("test.user");

        verify(userRepository, times(1)).findByUsernameAndIsActiveTrue("test.user");
        verify(userRepository, times(1)).save(user);
        assertFalse(user.isActive());
    }

    @Test
    void whenDeleteNonExistingUser_thenThrowException() {
        when(userRepository.findByUsernameAndIsActiveTrue("nonexistent"))
                .thenReturn(Optional.empty());

        MutualFundManagerException exception =
                assertThrows(
                        MutualFundManagerException.class,
                        () -> userService.deleteUserByUsername("nonexistent"));

        assertEquals("User not found: nonexistent", exception.getMessage());

        verify(userRepository, times(1)).findByUsernameAndIsActiveTrue("nonexistent");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void whenAddExistingUserAsAdmin_thenSetIsAdminToTrue() {
        when(userRepository.findByUsernameAndIsActiveTrue("test.user"))
                .thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        UserResponse result = userService.addAsAdmin("test.user");

        assertNotNull(result);
        assertTrue(user.isAdmin());

        verify(userRepository, times(1)).findByUsernameAndIsActiveTrue("test.user");
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void whenAddNonExistingUserAsAdmin_thenThrowException() {
        when(userRepository.findByUsernameAndIsActiveTrue("nonexistent"))
                .thenReturn(Optional.empty());

        MutualFundManagerException exception =
                assertThrows(
                        MutualFundManagerException.class,
                        () -> userService.addAsAdmin("nonexistent"));

        assertEquals("User not found: nonexistent", exception.getMessage());

        verify(userRepository, times(1)).findByUsernameAndIsActiveTrue("nonexistent");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void whenRegisterUser_thenPasswordIsEncoded() {
        when(userRepository.findByUsername("test.user")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Password@123")).thenReturn("encodedPassword");

        User savedUser =
                User.builder()
                        .id(1L)
                        .username("test.user")
                        .password("encodedPassword")
                        .firstName("First")
                        .lastName("User")
                        .email("test@example.com")
                        .isAdmin(false)
                        .isActive(true)
                        .build();

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        userService.registerUser(validUserRequest);

        verify(passwordEncoder, times(1)).encode("Password@123");
    }
}
