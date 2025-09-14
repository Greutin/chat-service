package com.dbakanov.chatapp.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "NewPasswordRequest", description = "Request body to set new password")
public record NewPasswordRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, max = 100) String newPassword
) {}
