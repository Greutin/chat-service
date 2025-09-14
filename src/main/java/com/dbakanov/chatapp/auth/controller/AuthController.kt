package com.dbakanov.chatapp.auth.controller

import com.dbakanov.chatapp.auth.dto.*
import com.dbakanov.chatapp.auth.service.AuthService
import io.github.resilience4j.ratelimiter.annotation.RateLimiter
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(
    name = "Authentication",
    description = "Endpoints for user authentication: register, login, token refresh and password reset"
)
@RestController
@RequestMapping("/api/auth")
@RateLimiter(name = "default")
class AuthController(
    private val authService: AuthService
) {

    @Operation(summary = "Register", description = "Register a new user and return access and refresh tokens")
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Register successfully - returns tokens",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = AuthResponse::class)
                )]
            ),
            ApiResponse(responseCode = "400", description = "Validation error or bad request")
        ]
    )
    @PostMapping("/register")
    fun register(@Valid @RequestBody req: RegisterRequest): AuthResponse =
        authService.register(req)

    @Operation(summary = "Login", description = "Authentication user and return access and refresh tokens")
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Logged in successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = AuthResponse::class)
                )]
            ),
            ApiResponse(responseCode = "400", description = "Validation error or bad request"),
            ApiResponse(responseCode = "401", description = "Invalid credentials"),
            ApiResponse(responseCode = "404", description = "User not found")
        ]
    )
    @PostMapping("/login")
    @RateLimiter(name = "rateLimiterApi")
    fun login(@Valid @RequestBody req: LoginRequest): AuthResponse =
        authService.login(req)

    @Operation(
        summary = "Refresh tokens",
        description = "Exchange a valid refresh token for a new access and refresh token"
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Tokens refreshed",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = AuthResponse::class)
                )]
            ),
            ApiResponse(responseCode = "400", description = "Validation error or bad request"),
            ApiResponse(responseCode = "401", description = "Invalid refresh token")
        ]
    )
    @PostMapping("/refresh")
    fun refresh(@Valid @RequestBody req: RefreshRequest): AuthResponse =
        authService.refresh(req)

    @Operation(
        summary = "Request password reset",
        description = "Request a password reset link to be sent to the user's email"
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Reset link sent"),
            ApiResponse(responseCode = "404", description = "User not found")
        ]
    )
    @PostMapping("/reset/request")
    fun resetRequest(@Valid @RequestBody req: ResetPasswordRequest): String =
        authService.resetRequest(req)

    @Operation(summary = "Confirm password reset", description = "Set a new password for a user")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Password updated successfully"),
            ApiResponse(responseCode = "404", description = "User not found")
        ]
    )
    @PostMapping("/reset/confirm")
    fun resetConfirm(@Valid @RequestBody req: NewPasswordRequest): String =
        authService.resetConfirm(req)
}