package com.dbakanov.chatapp.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(name = "RefreshRequest", description = "Request body containing refresh token")
public record RefreshRequest(@NotBlank String refreshToken) {
}
