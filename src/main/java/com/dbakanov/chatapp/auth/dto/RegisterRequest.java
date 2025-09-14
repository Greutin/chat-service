package com.dbakanov.chatapp.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "RegisterRequest", description = "Request body for user registration")
public record RegisterRequest(
        @NotBlank @Schema(description = "Requested username", example = "john_doe") @Size(min = 3, max = 50) String username,
        @NotBlank @Email @Schema(description = "User email", example = "john@example.com") String email,
        @NotBlank @Size(min = 6, max = 100) @Schema(description = "User password", example = "P@ssw0rd") String password
) {}
