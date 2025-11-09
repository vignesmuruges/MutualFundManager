package com.assessment.mutualfundmanager.user;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.assessment.mutualfundmanager.exception.MutualFundManagerException;
import com.assessment.mutualfundmanager.user.dto.UserRequest;
import com.assessment.mutualfundmanager.user.dto.UserResponse;

import static com.assessment.mutualfundmanager.user.User.buildUserFrom;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse registerUser(UserRequest userRequest) {
        checkForValidUsername(userRequest.username());
        checkForValidPassword(userRequest.password());
        User user = buildUserFrom(userRequest);
        user.setPassword(passwordEncoder.encode(userRequest.password()));
        return userRepository.save(user).toUserResponse();
    }

    private void checkForValidPassword(String password) {
        checkPasswordLength(password);
        checkSpecialCharacters(password);
    }

    private static void checkSpecialCharacters(String password) {
        boolean hasSpecialChar =
                password.contains("@")
                        || password.contains("#")
                        || password.contains("$")
                        || password.contains("%");
        if (!hasSpecialChar) {
            throw new MutualFundManagerException(
                    "Password must contain at least one special character (@, #, $, %)",
                    "Password Validation Error");
        }
    }

    private static void checkPasswordLength(String password) {
        if (password.length() < 8) {
            throw new MutualFundManagerException(
                    "Password must be at least 8 characters long", "Password Validation Error");
        }
    }

    private void checkForValidUsername(String username) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }
    }

    public UserResponse getUserByUsername(String username) {
        User user =
                userRepository
                        .findByUsernameAndIsActiveTrue(username)
                        .orElseThrow(
                                () ->
                                        new MutualFundManagerException(
                                                "User not found: " + username, 404, "Not Found"));
        return user.toUserResponse();
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(User::toUserResponse)
                .collect(Collectors.toList());
    }

    public void deleteUserByUsername(String username) {
        User user =
                userRepository
                        .findByUsernameAndIsActiveTrue(username)
                        .orElseThrow(
                                () ->
                                        new MutualFundManagerException(
                                                "User not found: " + username, 404, "Not Found"));
        user.setActive(false);
        userRepository.save(user);
    }

    public UserResponse addAsAdmin(String username) {
        User user =
                userRepository
                        .findByUsernameAndIsActiveTrue(username)
                        .orElseThrow(
                                () ->
                                        new MutualFundManagerException(
                                                "User not found: " + username, 404, "Not Found"));
        user.setAdmin(true);
        return userRepository.save(user).toUserResponse();
    }
}
