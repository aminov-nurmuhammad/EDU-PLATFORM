package org.example.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.request.*;
import org.example.response.AuthResponse;
import org.example.response.PhoneCheckResponse;
import org.example.response.SuccessResponse;
import org.example.response.UserProfileDto;
import org.example.service.AuthService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {
    private final AuthService authService;

    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(201).body(authService.register(request, null));
    }

    @PostMapping(value = "/register/with-role", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AuthResponse> registerWithRole(@Valid @RequestBody RegisterWithRoleRequest request) {
        RegisterRequest registerRequest = RegisterRequest.builder()
                .phone(request.getPhone())
                .password(request.getPassword())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .build();
        return ResponseEntity.status(201).body(authService.register(registerRequest, request.getRole()));
    }

    @PostMapping(value = "/complete-profile", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfileDto> completeProfile(@Valid @RequestBody CompleteProfileRequest request) {
        return ResponseEntity.ok(authService.completeProfile(request));
    }

    @PostMapping(value = "/update-profile-image", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfileDto> updateProfileImage(@Valid @RequestBody UpdateProfileImageRequest request) {
        return ResponseEntity.ok(authService.updateProfileImage(request));
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping(value = "/social/{provider}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AuthResponse> socialLogin(@PathVariable String provider, @Valid @RequestBody SocialLoginRequest request) {
        return ResponseEntity.ok(authService.socialLogin(provider, request));
    }

    @PostMapping(value = "/logout", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse> logout(@Valid @RequestBody LogoutRequest request) {
        authService.logout(request);
        return ResponseEntity.ok(new SuccessResponse("Successfully logged out"));
    }

    @PostMapping(value = "/refresh", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refreshToken(request));
    }

    @PostMapping(value = "/verify-code", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse> verifyCode(@Valid @RequestBody SmsVerifyRequest request) {
        authService.verifyCode(request);
        return ResponseEntity.ok(new SuccessResponse("Phone verification code validated successfully"));
    }

    @PostMapping(value = "/send-code", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse> sendCode(@Valid @RequestBody SendCodeRequest request) {
        authService.sendCode(request);
        return ResponseEntity.ok(new SuccessResponse("Verification code sent to phone"));
    }

    @PostMapping(value = "/send-otp", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse> sendOtp(@Valid @RequestBody SendCodeRequest request) {
        authService.sendOtp(request);
        return ResponseEntity.ok(new SuccessResponse("OTP sent to phone for login"));
    }

    @PostMapping(value = "/verify-otp", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AuthResponse> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        return ResponseEntity.ok(authService.verifyOtp(request));
    }

    @PostMapping(value = "/forgot-password", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.initiateForgotPassword(request);
        return ResponseEntity.ok(new SuccessResponse("Password reset code sent to phone"));
    }

    @PostMapping(value = "/reset-password", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(new SuccessResponse("Password reset completed successfully"));
    }

    @GetMapping(value = "/me", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfileDto> me() {
        return ResponseEntity.ok(authService.getCurrentUser());
    }

    @GetMapping(value = "/check-phone", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PhoneCheckResponse> checkPhone(@RequestParam("phone") @Valid String phone) {
        return ResponseEntity.ok(authService.checkPhoneExists(phone));
    }

    @PostMapping(value = "/switch-role", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfileDto> switchRole(@Valid @RequestBody SwitchRoleRequest request) {
        return ResponseEntity.ok(authService.switchRole(request));
    }

    @PostMapping(value = "/impersonate", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<AuthResponse> impersonate(@Valid @RequestBody ImpersonateRequest request) {
        return ResponseEntity.ok(authService.impersonate(request));
    }
}