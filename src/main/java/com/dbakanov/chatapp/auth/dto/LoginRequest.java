package com.dbakanov.chatapp.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(name = "LoginRequest", description = "Request body for user login")
public record LoginRequest(
        @NotBlank String username,
        @NotBlank String password
) {}
