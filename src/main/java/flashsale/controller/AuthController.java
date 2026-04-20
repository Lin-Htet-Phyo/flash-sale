package flashsale.controller;

import flashsale.dto.request.LoginRequest;
import flashsale.dto.request.OtpVerifyRequest;
import flashsale.dto.request.UserRequest;
import flashsale.dto.response.UserResponse;
import flashsale.exception.ApiResponse;
import flashsale.exception.UnauthorizedException;
import flashsale.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ApiResponse<UserResponse> register(@RequestBody @Valid UserRequest request) {

        UserResponse response = authService.register(request);

        return ApiResponse.success(response, "User registered " +
                "successfully. OTP sent.");
    }

    @PostMapping("/verify-otp")
    public ApiResponse<String> verifyOtp(@RequestBody @Valid OtpVerifyRequest request) {

        authService.verifyOtp(request.getIdentifier(), request.getCode());

        return ApiResponse.success(null, "OTP verified successfully");
    }

    @PostMapping("/resend-otp")
    public ApiResponse<String> resendOtp(@RequestParam String identifier) {

        authService.resendOtp(identifier);

        return ApiResponse.success(null, "OTP resent successfully");
    }

    @PostMapping("/login")
    public ApiResponse<String> login(@RequestBody @Valid LoginRequest request) {

        String token = authService.login(
                request.getIdentifier(),
                request.getPassword()
        );

        return ApiResponse.success(token, "Login successful");
    }

    @PostMapping("/logout")
    public ApiResponse<String> logout(HttpServletRequest request) {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("Invalid token");
        }

        String token = authHeader.substring(7);

        authService.logout(token);

        return ApiResponse.success(null, "Logout successful");
    }
}