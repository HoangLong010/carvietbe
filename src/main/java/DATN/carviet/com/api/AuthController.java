package DATN.carviet.com.api;

import DATN.carviet.com.application.command.request.AuthRequest;
import DATN.carviet.com.application.command.request.RefreshTokenRequest;
import DATN.carviet.com.application.command.request.ResetPasswordRequest;
import DATN.carviet.com.application.command.response.AuthResponse;
import DATN.carviet.com.application.command.response.ProfileResponse;
import DATN.carviet.com.application.service.AuthService;
import DATN.carviet.com.application.service.authen.JwtUtil;
import codec.common.Response;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RestController
@RequestMapping("/api/v1")
public class AuthController {
    AuthService authService;
    JwtUtil jwtUtil;

    @PostMapping("/auth/login")
    public Mono<Response<AuthResponse>> login(@RequestBody AuthRequest request){
        return Mono.just(Response.of(authService.login(request).getData()).success("Đăng nhập thành công", 200));
    }


    @PostMapping("/auth/refresh")
    public Mono<Response<AuthResponse>> refresh(@RequestBody RefreshTokenRequest refreshTokenRequest) {
        return Mono.just(Response.of(authService.refresh(refreshTokenRequest).getData()).success("Thành công", 200));
    }

    @PostMapping("/auth/logout")
    public Mono<Response<Object>> logout(@RequestBody RefreshTokenRequest refreshToken) {
        // Với JWT, logout có thể được xử lý client-side hoặc lưu token blacklist
        return Mono.just(Response.ok().success("Thành công", 200));
    }

    @GetMapping("/profile")
    public Mono<Response<ProfileResponse>> getProfile(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            Response<ProfileResponse> res = new Response<>();
            res.setSuccess(false);
            res.setCode(401);
            res.setMessage("Thiếu token");
            return Mono.just(res);
        }

        String token = authHeader.substring(7);
        ProfileResponse profileResponse = authService.getProfileUser(token).getData();

        return Mono.just(Response.of(profileResponse).success("Thành công", 200));
    }

    @PostMapping("/reset-password")
    public Mono<Response<Object>> resetPassword(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader,
            @RequestBody ResetPasswordRequest resetPasswordRequest) {
        String userId = jwtUtil.getUserIdFromToken(authHeader);
        authService.resetPassword(resetPasswordRequest, userId);
        return Mono.just(Response.ok().success("Thành công", 201));
    }
}
