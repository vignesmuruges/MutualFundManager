package com.assessment.mutualfundmanager.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "User registration request")
public record UserRequest(
        @Schema(description = "User's first name", example = "Vignesh") String firstName,
        @Schema(description = "User's last name", example = "Murugesan") String lastName,
        @Schema(description = "User's email address", example = "vignesmuruges@gmail.com")
                String email,
        @Schema(
                        description = "Unique username for login",
                        example = "vignesmuruges",
                        requiredMode = Schema.RequiredMode.REQUIRED)
                String username,
        @Schema(
                        description = "Password (min 8 chars, must contain @, #, $, or %)",
                        example = "SecurePass@123",
                        requiredMode = Schema.RequiredMode.REQUIRED)
                String password,
        @Schema(description = "Admin privilege flag", example = "false") boolean isAdmin) {}
