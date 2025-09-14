package com.dbakanov.chatapp.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AuthResponse", description = "Returned tokens")
public record AuthResponse(
        @Schema(description = "Access JWT token") String accessToken,
        @Schema(description = "Refresh JWT token") String refreshToken
) {}
