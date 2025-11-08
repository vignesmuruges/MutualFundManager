package com.assessment.mutualfundmanager.user;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.assessment.mutualfundmanager.user.dto.UserRequest;
import com.assessment.mutualfundmanager.user.dto.UserResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/user")
@Tag(
        name = "User Management",
        description = "APIs for user registration, authentication, and profile management")
public class UserController {
    UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
            summary = "Register a new user",
            description =
                    "Creates a new user account with username, password, and profile information. Password must be at least 8 characters and contain special characters (@, #, $, %).")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "201",
                        description = "User successfully registered",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = UserResponse.class))),
                @ApiResponse(
                        responseCode = "400",
                        description =
                                "Invalid input - username already exists or password doesn't meet requirements",
                        content = @Content),
                @ApiResponse(
                        responseCode = "500",
                        description = "Internal server error",
                        content = @Content)
            })
    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(@RequestBody UserRequest userRequest) {
        UserResponse response = userService.registerUser(userRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Get all users (Admin only)",
            description = "Returns a list of all registered users. Only accessible by admin users.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Users retrieved successfully",
                        content = @Content(mediaType = "application/json")),
                @ApiResponse(
                        responseCode = "403",
                        description = "Forbidden - Admin access required",
                        content = @Content),
                @ApiResponse(
                        responseCode = "401",
                        description = "Unauthorized - authentication required",
                        content = @Content)
            })
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @Operation(
            summary = "Get user by username (Admin only)",
            description = "Returns user details by their username. Only accessible by admin users.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "User retrieved successfully",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = UserResponse.class))),
                @ApiResponse(
                        responseCode = "404",
                        description = "User not found",
                        content = @Content),
                @ApiResponse(
                        responseCode = "403",
                        description = "Forbidden - Admin access required",
                        content = @Content),
                @ApiResponse(
                        responseCode = "401",
                        description = "Unauthorized - authentication required",
                        content = @Content)
            })
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{username}")
    public ResponseEntity<UserResponse> getUserByUsername(@PathVariable String username) {
        UserResponse user = userService.getUserByUsername(username);
        return ResponseEntity.ok(user);
    }

    @Operation(
            summary = "Delete a user by username (Admin only)",
            description =
                    "Deactivates a user by setting their isActive flag to false. The user remains in the system but cannot login. Only accessible by admin users.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "204",
                        description = "User deactivated successfully",
                        content = @Content),
                @ApiResponse(
                        responseCode = "404",
                        description = "User not found",
                        content = @Content),
                @ApiResponse(
                        responseCode = "403",
                        description = "Forbidden - Admin access required",
                        content = @Content),
                @ApiResponse(
                        responseCode = "401",
                        description = "Unauthorized - authentication required",
                        content = @Content)
            })
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{username}")
    public ResponseEntity<Void> deleteUser(@PathVariable String username) {
        userService.deleteUserByUsername(username);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Promote user to admin (Admin only)",
            description =
                    "Grants admin privileges to a user by their username. Only accessible by admin users.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "User successfully promoted to admin",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = UserResponse.class))),
                @ApiResponse(
                        responseCode = "404",
                        description = "User not found",
                        content = @Content),
                @ApiResponse(
                        responseCode = "403",
                        description = "Forbidden - Admin access required",
                        content = @Content),
                @ApiResponse(
                        responseCode = "401",
                        description = "Unauthorized - authentication required",
                        content = @Content)
            })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/add-as-admin/{username}")
    public ResponseEntity<UserResponse> addAsAdmin(@PathVariable String username) {
        UserResponse response = userService.addAsAdmin(username);
        return ResponseEntity.ok(response);
    }
}
