package com.dbakanov.chatapp.auth.controller;


import com.dbakanov.chatapp.auth.dto.*;
import com.dbakanov.chatapp.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    void register_ValidRequest_ReturnsAuthResponse() {
        RegisterRequest request = new RegisterRequest(
                "username",
                "mail@mail.com",
                "testpassword"
        );
        AuthResponse expectedResponse = new AuthResponse("new-access-token", "new-refresh-token");
        when(authService.register(any(RegisterRequest.class))).thenReturn(expectedResponse);

        AuthResponse actualResponse = authController.register(request);

        assertEquals(expectedResponse, actualResponse);
        verify(authService).register(request);
    }

    @Test
    void login_ValidRequest_ReturnsAuthResponse() {
        LoginRequest request = new LoginRequest("username", "password");
        AuthResponse expectedResponse = new AuthResponse("new-access-token", "new-refresh-token");
        when(authService.login(any(LoginRequest.class))).thenReturn(expectedResponse);

        AuthResponse actualResponse = authController.login(request);

        assertEquals(expectedResponse, actualResponse);
        verify(authService).login(request);
    }

    @Test
    void login_InvalidCredentials_ThrowsException() {
        LoginRequest request = new LoginRequest("username", "password");
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        assertThrows(ResponseStatusException.class, () -> authController.login(request));
    }

    @Test
    void refresh_ValidRequest_ReturnsAuthResponse() {
        RefreshRequest request = new RefreshRequest("refreshtoken");
        AuthResponse expectedResponse = new AuthResponse("new-access-token", "new-refresh-token");
        when(authService.refresh(any(RefreshRequest.class))).thenReturn(expectedResponse);

        AuthResponse actualResponse = authController.refresh(request);

        assertEquals(expectedResponse, actualResponse);
        verify(authService).refresh(request);
    }

    @Test
    void resetRequest_ValidRequest_ReturnsSuccessMessage() {
        ResetPasswordRequest request = new ResetPasswordRequest("mail@mail.com");
        String expectedResponse = "Reset link sent";
        when(authService.resetRequest(any(ResetPasswordRequest.class))).thenReturn(expectedResponse);

        String actualResponse = authController.resetRequest(request);

        assertEquals(expectedResponse, actualResponse);
        verify(authService).resetRequest(request);
    }

    @Test
    void resetConfirm_ValidRequest_ReturnsSuccessMessage() {
        NewPasswordRequest request = new NewPasswordRequest("mail@mail.com", "new-password");
        String expectedResponse = "Password updated";
        when(authService.resetConfirm(any(NewPasswordRequest.class))).thenReturn(expectedResponse);

        String actualResponse = authController.resetConfirm(request);

        assertEquals(expectedResponse, actualResponse);
        verify(authService).resetConfirm(request);
    }

    @Test
    void refresh_InvalidToken_ThrowsException() {
        RefreshRequest request = new RefreshRequest("refreshtoken");
        when(authService.refresh(any(RefreshRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        assertThrows(ResponseStatusException.class, () -> authController.refresh(request));
    }
}