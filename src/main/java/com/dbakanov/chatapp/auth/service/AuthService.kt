package com.dbakanov.chatapp.auth.service

import com.dbakanov.chatapp.auth.dto.*
import com.dbakanov.chatapp.auth.security.JwtService
import com.dbakanov.chatapp.chat.entity.User
import com.dbakanov.chatapp.common.repository.UserRepository
import com.dbakanov.chatapp.exceptions.InvalidCredentialsException
import com.dbakanov.chatapp.exceptions.InvalidTokenException
import com.dbakanov.chatapp.exceptions.UserAlreadyExistsException
import com.dbakanov.chatapp.exceptions.UserNotFoundException
import io.micrometer.core.instrument.MeterRegistry
import org.springframework.cache.annotation.CacheEvict
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
open class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService,
    private val meterRegistry: MeterRegistry,
) {

    fun register(req: RegisterRequest): AuthResponse {
        if (userRepository.existsByEmail(req.email) || userRepository.existsByUsername(req.username)) {
            throw UserAlreadyExistsException("Email or Username is already in use")
        }

        val user = User(
            req.username,
            req.email,
            passwordEncoder.encode(req.password)
        )

        val savedUser = userRepository.save(user)

        return AuthResponse(
            jwtService.generateAccessToken(savedUser.username, savedUser.id!!),
            jwtService.generateRefreshToken(savedUser.username, savedUser.id!!)
        )
    }

    fun login(req: LoginRequest): AuthResponse {
        val user = userRepository.findByUsername(req.username)
            .orElseThrow { UserNotFoundException("User not found") }

        if (!passwordEncoder.matches(req.password, user.password)) {
            meterRegistry.counter("auth.login", "status", "failure", "reason", InvalidCredentialsException::class.simpleName).increment()
            throw InvalidCredentialsException("Invalid password")
        }

        meterRegistry.counter("auth.login", "status", "success").increment()
        return AuthResponse(
            jwtService.generateAccessToken(user.username, user.id!!),
            jwtService.generateRefreshToken(user.username, user.id!!)
        )
    }

    fun refresh(req: RefreshRequest): AuthResponse {
        if (!jwtService.validateToken(req.refreshToken)) {
            throw InvalidTokenException("Invalid refresh token")
        }

        val username = jwtService.extractUsername(req.refreshToken).orElseThrow {
            InvalidTokenException("Cannot extract username from token")
        }

        val userId = jwtService.extractUserId(req.refreshToken).orElseThrow {
            InvalidTokenException("Cannot extract userId from token")
        }

        return AuthResponse(
            jwtService.generateAccessToken(username, userId),
            jwtService.generateRefreshToken(username, userId)
        )
    }

    fun resetRequest(req: ResetPasswordRequest): String {
        val user = userRepository.findByEmail(req.email)
            .orElseThrow { UserNotFoundException("User not found") }

        return "Password reset link sent to ${user.email}"
    }

    @CacheEvict(value = ["users"], key = "#user.username")
    open fun resetConfirm(req: NewPasswordRequest): String {
        val user = userRepository.findByEmail(req.email)
            .orElseThrow { UserNotFoundException("User not found") }

        user.password = passwordEncoder.encode(req.newPassword)!!
        userRepository.save(user)

        return "Password updated successfully"
    }
}