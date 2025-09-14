package com.dbakanov.chatapp.auth.service;

import com.dbakanov.chatapp.auth.dto.*;
import com.dbakanov.chatapp.auth.security.JwtService;
import com.dbakanov.chatapp.chat.entity.User;
import com.dbakanov.chatapp.common.repository.UserRepository;
import com.dbakanov.chatapp.exceptions.InvalidCredentialsException;
import com.dbakanov.chatapp.exceptions.InvalidTokenException;
import com.dbakanov.chatapp.exceptions.UserAlreadyExistsException;
import com.dbakanov.chatapp.exceptions.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private MeterRegistry meterRegistry;

    @Mock
    private Counter counter;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_NewUser_ReturnsAuthResponse() {
        RegisterRequest request = new RegisterRequest("user", "user@example.com", "password");
        User user = new User("user", "user@example.com", "encodedPassword");
        UUID userId = UUID.randomUUID();
        user.setId(userId);

        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(jwtService.generateAccessToken(anyString(), any())).thenReturn("accessToken");
        when(jwtService.generateRefreshToken(anyString(), any())).thenReturn("refreshToken");

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("accessToken", response.accessToken());
        assertEquals("refreshToken", response.refreshToken());
        verify(userRepository).save(any(User.class));
        verify(jwtService).generateAccessToken("user", userId);
        verify(jwtService).generateRefreshToken("user", userId);
    }

    @Test
    void register_ExistingEmail_ThrowsException() {
        RegisterRequest request = new RegisterRequest("user", "existing@example.com", "password");

        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void register_ExistingUsername_ThrowsException() {
        RegisterRequest request = new RegisterRequest("existing", "user@example.com", "password");

        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByUsername(anyString())).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void login_ValidCredentials_ReturnsAuthResponse() {
        LoginRequest request = new LoginRequest("user", "password");
        User user = new User("user", "user@example.com", "encodedPassword");
        UUID userId = UUID.randomUUID();
        user.setId(userId);

        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(jwtService.generateAccessToken(anyString(), any()))
                .thenReturn("accessToken");
        when(jwtService.generateRefreshToken(anyString(), any()))
                .thenReturn("refreshToken");
        when(meterRegistry.counter(anyString(), anyString(), anyString()))
                .thenReturn(counter);

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("accessToken", response.accessToken());
        assertEquals("refreshToken", response.refreshToken());
        verify(meterRegistry).counter("auth.login", "status", "success");
        verify(counter).increment();
    }

    @Test
    void login_UserNotFound_ThrowsException() {
        LoginRequest request = new LoginRequest("unknown", "password");

        when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> authService.login(request));
    }

    @Test
    void login_InvalidPassword_ThrowsExceptionAndIncrementsCounter() {
        LoginRequest request = new LoginRequest("user", "wrongpassword");
        User user = new User("user", "user@example.com", "encodedPassword");

        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);
        when(meterRegistry.counter(anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(counter);

        assertThrows(InvalidCredentialsException.class, () -> authService.login(request));
        verify(meterRegistry).counter("auth.login", "status", "failure", "reason", "InvalidCredentialsException");
        verify(counter).increment();
    }

    @Test
    void refresh_ValidToken_ReturnsNewTokens() {
        RefreshRequest request = new RefreshRequest("validRefreshToken");

        when(jwtService.validateToken(anyString())).thenReturn(true);
        when(jwtService.extractUsername(anyString())).thenReturn(Optional.of("user"));
        when(jwtService.extractUserId(anyString())).thenReturn(Optional.of(UUID.randomUUID()));
        when(jwtService.generateAccessToken(anyString(), any()))
                .thenReturn("newAccessToken");
        when(jwtService.generateRefreshToken(anyString(), any()))
                .thenReturn("newRefreshToken");

        AuthResponse response = authService.refresh(request);

        assertNotNull(response);
        assertEquals("newAccessToken", response.accessToken());
        assertEquals("newRefreshToken", response.refreshToken());
        verify(jwtService).validateToken("validRefreshToken");
    }

    @Test
    void refresh_InvalidToken_ThrowsException() {
        RefreshRequest request = new RefreshRequest("invalidToken");

        when(jwtService.validateToken(anyString())).thenReturn(false);

        assertThrows(InvalidTokenException.class, () -> authService.refresh(request));
    }

    @Test
    void refresh_CannotExtractUsername_ThrowsException() {
        RefreshRequest request = new RefreshRequest("validButMissingUsername");

        when(jwtService.validateToken(anyString())).thenReturn(true);
        when(jwtService.extractUsername(anyString())).thenReturn(Optional.empty());

        assertThrows(InvalidTokenException.class, () -> authService.refresh(request));
    }

    @Test
    void resetRequest_ValidEmail_ReturnsSuccessMessage() {
        ResetPasswordRequest request = new ResetPasswordRequest("user@example.com");
        User user = new User("user", "user@example.com", "encodedPassword");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));

        String result = authService.resetRequest(request);

        assertEquals("Password reset link sent to user@example.com", result);
        verify(userRepository).findByEmail("user@example.com");
    }

    @Test
    void resetRequest_EmailNotFound_ThrowsException() {
        ResetPasswordRequest request = new ResetPasswordRequest("unknown@example.com");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> authService.resetRequest(request));
    }

    @Test
    void resetConfirm_ValidRequest_ReturnsSuccessMessage() {
        NewPasswordRequest request = new NewPasswordRequest("user@example.com", "newPassword");
        User user = new User("user", "user@example.com", "oldEncodedPassword");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(anyString())).thenReturn("newEncodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);

        String result = authService.resetConfirm(request);

        assertEquals("Password updated successfully", result);
        verify(userRepository).save(user);
        assertEquals("newEncodedPassword", user.getPassword());
    }

    @Test
    void resetConfirm_EmailNotFound_ThrowsException() {
        NewPasswordRequest request = new NewPasswordRequest("unknown@example.com", "newPassword");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> authService.resetConfirm(request));
        verify(userRepository, never()).save(any(User.class));
    }
}