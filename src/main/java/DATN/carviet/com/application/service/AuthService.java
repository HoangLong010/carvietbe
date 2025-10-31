package DATN.carviet.com.application.service;

import DATN.carviet.com.application.command.request.AuthRequest;
import DATN.carviet.com.application.command.request.RefreshTokenRequest;
import DATN.carviet.com.application.command.request.ResetPasswordRequest;
import DATN.carviet.com.application.command.response.AuthResponse;
import DATN.carviet.com.application.command.response.ProfileResponse;
import codec.common.Response;

public interface AuthService {
    Response<AuthResponse> login(AuthRequest authRequest);
    Response<AuthResponse> refresh(RefreshTokenRequest refreshTokenRequest);
    Response<ProfileResponse> getProfileUser(String token);
    void resetPassword(ResetPasswordRequest resetPasswordRequest, String userId);
}
