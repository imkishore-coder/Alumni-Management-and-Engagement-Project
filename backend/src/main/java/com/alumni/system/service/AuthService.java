package com.alumni.system.service;

import com.alumni.system.dto.request.*;
import com.alumni.system.dto.response.ApiResponse;
import com.alumni.system.dto.response.AuthResponse;

public interface AuthService {

    ApiResponse<Void> register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(RefreshTokenRequest request);

    ApiResponse<Void> verifyEmail(String token);

    ApiResponse<Void> forgotPassword(ForgotPasswordRequest request);

    ApiResponse<Void> resetPassword(ResetPasswordRequest request);
}
