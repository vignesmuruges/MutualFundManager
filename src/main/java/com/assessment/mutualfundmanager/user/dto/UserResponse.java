package com.assessment.mutualfundmanager.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "User response after successful registration or retrieval")
public record UserResponse(
        @Schema(description = "Unique user identifier", example = "1") Long id,
        @Schema(description = "Username for login", example = "vignesmuruges") String username,
        @Schema(description = "User's first name", example = "Vignesh") String firstName,
        @Schema(description = "User's last name", example = "Murugesan") String lastName,
        @Schema(description = "User's email address", example = "vignesmuruges@gmail.com")
                String email,
        @Schema(description = "Admin privilege flag", example = "false") boolean isAdmin) {}
