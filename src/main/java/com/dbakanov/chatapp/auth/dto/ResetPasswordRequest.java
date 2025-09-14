package com.dbakanov.chatapp.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(name = "ResetPasswordRequest", description = "Request body to ask for password reset")
public record ResetPasswordRequest(
        @NotBlank @Email String email
) {}
