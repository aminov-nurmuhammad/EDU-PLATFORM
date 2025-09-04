package org.example.service;

import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.entity.TeacherProfile;
import org.example.entity.User;
import org.example.entity.enums.RoleType;
import org.example.exception.*;
import org.example.repository.TeacherProfileRepository;
import org.example.repository.UserRepository;
import org.example.request.*;
import org.example.response.AuthResponse;
import org.example.response.PhoneCheckResponse;
import org.example.response.UserProfileDto;
import org.example.util.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final TeacherProfileRepository teacherProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final SmsService smsService;
    private final ConcurrentHashMap<String, Integer> smsAttempts = new ConcurrentHashMap<>();
    private static final int MAX_SMS_ATTEMPTS = 3;
    private static final int MAX_VERIFY_ATTEMPTS = 5;

    @Transactional
    public AuthResponse register(RegisterRequest request, RoleType role) {
        if (request == null || request.getPhone() == null || request.getPassword() == null) {
            throw new BadRequestException("Phone number and password are required fields", "MISSING_REQUIRED_FIELDS");
        }
        if (isValidPhone(request.getPhone())) {
            throw new BadRequestException("Phone number format is invalid; use international format (e.g., +1234567890)", "INVALID_PHONE_FORMAT");
        }
        if (userRepository.existsByPhoneNumber(request.getPhone())) {
            throw new ConflictException("The provided phone number is already registered with another account", "PHONE_ALREADY_REGISTERED");
        }
        if (request.getEmail() != null && userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("The provided email address is already registered with another account", "EMAIL_ALREADY_REGISTERED");
        }
        if (role != null && !EnumSet.of(RoleType.STUDENT, RoleType.TEACHER, RoleType.ADMIN).contains(role)) {
            throw new BadRequestException("The specified role is not supported", "INVALID_ROLE");
        }

        User user = new User();
        user.setPhoneNumber(request.getPhone());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setRoles(role != null ? EnumSet.of(RoleType.STUDENT, role) : EnumSet.of(RoleType.STUDENT));
        user.setPhoneVerified(false);
        user.setCreatedAt(Instant.now());
        userRepository.save(user);

        if (role == RoleType.TEACHER) {
            TeacherProfile tp = new TeacherProfile();
            tp.setUser(user);
            teacherProfileRepository.save(tp);
        }

        smsService.sendCode(request.getPhone(), "REGISTRATION");
        return AuthResponse.builder()
                .token(jwtService.issueAccessToken(user))
                .refreshToken(jwtService.issueRefreshToken(user))
                .message("Registration successful. Please verify your phone number with the SMS code sent.")
                .build();
    }

    @Transactional
    public UserProfileDto completeProfile(CompleteProfileRequest request) {
        User user = jwtService.getCurrentUser();
        if (user == null) {
            throw new UnauthorizedException("User must be authenticated to update profile", "AUTHENTICATION_REQUIRED");
        }
        if (request.getUserId() == null || !user.getId().equals(request.getUserId())) {
            throw new ForbiddenException("You are not authorized to update another user's profile", "UNAUTHORIZED_PROFILE_UPDATE");
        }
        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getDateOfBirth() != null) user.setDateOfBirth(request.getDateOfBirth());
        if (request.getCountry() != null) user.setCountry(request.getCountry());
        if (request.getCity() != null) user.setCity(request.getCity());
        if (request.getEmail() != null) {
            if (isValidEmail(request.getEmail())) {
                throw new BadRequestException("Email address format is invalid (e.g., user@domain.com)", "INVALID_EMAIL_FORMAT");
            }
            if (userRepository.existsByEmail(request.getEmail()) && !request.getEmail().equals(user.getEmail())) {
                throw new ConflictException("The provided email address is already registered with another account", "EMAIL_ALREADY_REGISTERED");
            }
            user.setEmail(request.getEmail());
        }
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);
        return UserProfileDto.fromEntity(user);
    }

    @Transactional
    public UserProfileDto updateProfileImage(UpdateProfileImageRequest request) {
        User user = jwtService.getCurrentUser();
        if (user == null) {
            throw new UnauthorizedException("User must be authenticated to update profile image", "AUTHENTICATION_REQUIRED");
        }
        if (request == null || request.getProfileImageUrl() == null) {
            throw new BadRequestException("Profile image URL is required", "MISSING_PROFILE_IMAGE_URL");
        }
        if (!isValidUrl(request.getProfileImageUrl())) {
            throw new BadRequestException("Profile image URL is invalid; must be a valid URL (e.g., https://example.com/image.jpg)", "INVALID_PROFILE_IMAGE_URL");
        }
        user.setProfileImageUrl(request.getProfileImageUrl());
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);
        return UserProfileDto.fromEntity(user);
    }

    public AuthResponse login(LoginRequest request) {
        if (request == null || request.getPhone() == null || request.getPassword() == null) {
            throw new BadRequestException("Phone number and password are required fields", "MISSING_REQUIRED_FIELDS");
        }
        User user = userRepository.findByPhoneNumber(request.getPhone())
                .orElseThrow(() -> new UnauthorizedException("The provided phone number or password is incorrect", "INVALID_CREDENTIALS"));
        if (!user.isPhoneVerified()) {
            throw new ForbiddenException("Phone number is not verified; please verify your phone number", "PHONE_NOT_VERIFIED");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("The provided phone number or password is incorrect", "INVALID_CREDENTIALS");
        }
        return AuthResponse.builder()
                .token(jwtService.issueAccessToken(user))
                .refreshToken(jwtService.issueRefreshToken(user))
                .message("Login successful")
                .build();
    }

    public AuthResponse socialLogin(String provider, SocialLoginRequest request) {
        if (request == null || request.getEmail() == null) {
            throw new BadRequestException("Email address is required for social login", "MISSING_REQUIRED_FIELDS");
        }
        if (isValidEmail(request.getEmail())) {
            throw new BadRequestException("Email address format is invalid (e.g., user@domain.com)", "INVALID_EMAIL_FORMAT");
        }
        if (!isValidProvider(provider)) {
            throw new BadRequestException("The specified social login provider is not supported", "INVALID_PROVIDER");
        }
        User user = userRepository.findByEmail(request.getEmail()).orElseGet(() -> {
            User newUser = new User();
            newUser.setEmail(request.getEmail());
            newUser.setFirstName(request.getFirstName());
            newUser.setLastName(request.getLastName());
            newUser.setPhoneVerified(true);
            newUser.setRoles(EnumSet.of(RoleType.STUDENT));
            newUser.setCreatedAt(Instant.now());
            return userRepository.save(newUser);
        });
        return AuthResponse.builder()
                .token(jwtService.issueAccessToken(user))
                .refreshToken(jwtService.issueRefreshToken(user))
                .message("Social login successful")
                .build();
    }

    public void logout(LogoutRequest request) {
        if (request == null || request.getRefreshToken() == null) {
            throw new BadRequestException("Refresh token is required for logout", "MISSING_REFRESH_TOKEN");
        }
        jwtService.revokeRefresh(request.getRefreshToken());
    }

    public AuthResponse refreshToken(RefreshTokenRequest request) {
        if (request == null || request.getRefreshToken() == null) {
            throw new BadRequestException("Refresh token is required to refresh session", "MISSING_REFRESH_TOKEN");
        }
        User user = jwtService.parseRefreshToken(request.getRefreshToken());
        return AuthResponse.builder()
                .token(jwtService.issueAccessToken(user))
                .refreshToken(jwtService.issueRefreshToken(user))
                .message("Session refreshed successfully")
                .build();
    }

    @Transactional
    public void verifyCode(SmsVerifyRequest request) {
        if (request == null || request.getPhone() == null || request.getCode() == null) {
            throw new BadRequestException("Phone number and verification code are required", "MISSING_REQUIRED_FIELDS");
        }
        int attempts = smsAttempts.compute(request.getPhone(), (k, v) -> v == null ? 1 : v + 1);
        if (attempts > MAX_VERIFY_ATTEMPTS) {
            throw new TooManyRequestsException("Maximum verification attempts exceeded; please try again later", "EXCEEDED_VERIFICATION_ATTEMPTS");
        }
        smsService.verifyCode(request.getPhone(), request.getCode(), "REGISTRATION");
        User user = userRepository.findByPhoneNumber(request.getPhone())
                .orElseThrow(() -> new NotFoundException("No user found with the provided phone number", "USER_NOT_FOUND"));
        user.setPhoneVerified(true);
        userRepository.save(user);
        smsAttempts.remove(request.getPhone());
    }

    public void sendCode(SendCodeRequest request) {
        if (request == null || request.getPhone() == null) {
            throw new BadRequestException("Phone number is required to send verification code", "MISSING_REQUIRED_FIELDS");
        }
        if (isValidPhone(request.getPhone())) {
            throw new BadRequestException("Phone number format is invalid; use international format (e.g., +1234567890)", "INVALID_PHONE_FORMAT");
        }
        int attempts = smsAttempts.compute(request.getPhone(), (k, v) -> v == null ? 1 : v + 1);
        if (attempts > MAX_SMS_ATTEMPTS) {
            throw new TooManyRequestsException("Maximum SMS requests exceeded; please try again later", "EXCEEDED_SMS_REQUESTS");
        }
        smsService.sendCode(request.getPhone(), "REGISTRATION");
    }

    public void sendOtp(SendCodeRequest request) {
        if (request == null || request.getPhone() == null) {
            throw new BadRequestException("Phone number is required to send OTP", "MISSING_REQUIRED_FIELDS");
        }
        if (isValidPhone(request.getPhone())) {
            throw new BadRequestException("Phone number format is invalid; use international format (e.g., +1234567890)", "INVALID_PHONE_FORMAT");
        }
        if (!userRepository.existsByPhoneNumber(request.getPhone())) {
            throw new NotFoundException("No user found with the provided phone number", "USER_NOT_FOUND");
        }
        int attempts = smsAttempts.compute(request.getPhone(), (k, v) -> v == null ? 1 : v + 1);
        if (attempts > MAX_SMS_ATTEMPTS) {
            throw new TooManyRequestsException("Maximum SMS requests exceeded; please try again later", "EXCEEDED_SMS_REQUESTS");
        }
        smsService.sendCode(request.getPhone(), "OTP");
    }

    public AuthResponse verifyOtp(VerifyOtpRequest request) {
        if (request == null || request.getPhone() == null || request.getOtp() == null) {
            throw new BadRequestException("Phone number and OTP are required", "MISSING_REQUIRED_FIELDS");
        }
        int attempts = smsAttempts.compute(request.getPhone(), (k, v) -> v == null ? 1 : v + 1);
        if (attempts > MAX_VERIFY_ATTEMPTS) {
            throw new TooManyRequestsException("Maximum OTP verification attempts exceeded; please try again later", "EXCEEDED_VERIFICATION_ATTEMPTS");
        }
        smsService.verifyCode(request.getPhone(), request.getOtp(), "OTP");
        User user = userRepository.findByPhoneNumber(request.getPhone())
                .orElseThrow(() -> new NotFoundException("No user found with the provided phone number", "USER_NOT_FOUND"));
        smsAttempts.remove(request.getPhone());
        return AuthResponse.builder()
                .token(jwtService.issueAccessToken(user))
                .refreshToken(jwtService.issueRefreshToken(user))
                .message("OTP verified successfully")
                .build();
    }

    public void initiateForgotPassword(ForgotPasswordRequest request) {
        if (request == null || request.getPhone() == null) {
            throw new BadRequestException("Phone number is required to initiate password reset", "MISSING_REQUIRED_FIELDS");
        }
        if (isValidPhone(request.getPhone())) {
            throw new BadRequestException("Phone number format is invalid; use international format (e.g., +1234567890)", "INVALID_PHONE_FORMAT");
        }
        if (!userRepository.existsByPhoneNumber(request.getPhone())) {
            throw new NotFoundException("No user found with the provided phone number", "USER_NOT_FOUND");
        }
        int attempts = smsAttempts.compute(request.getPhone(), (k, v) -> v == null ? 1 : v + 1);
        if (attempts > MAX_SMS_ATTEMPTS) {
            throw new TooManyRequestsException("Maximum SMS requests exceeded; please try again later", "EXCEEDED_SMS_REQUESTS");
        }
        smsService.sendCode(request.getPhone(), "RESET_PASSWORD");
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (request == null || request.getPhone() == null || request.getNewPassword() == null || request.getCode() == null) {
            throw new BadRequestException("Phone number, new password, and verification code are required", "MISSING_REQUIRED_FIELDS");
        }
        int attempts = smsAttempts.compute(request.getPhone(), (k, v) -> v == null ? 1 : v + 1);
        if (attempts > MAX_VERIFY_ATTEMPTS) {
            throw new TooManyRequestsException("Maximum verification attempts exceeded; please try again later", "EXCEEDED_VERIFICATION_ATTEMPTS");
        }
        smsService.verifyCode(request.getPhone(), request.getCode(), "RESET_PASSWORD");
        User user = userRepository.findByPhoneNumber(request.getPhone())
                .orElseThrow(() -> new NotFoundException("No user found with the provided phone number", "USER_NOT_FOUND"));
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        smsAttempts.remove(request.getPhone());
    }

    public UserProfileDto getCurrentUser() {
        User user = jwtService.getCurrentUser();
        if (user == null) {
            throw new UnauthorizedException("User must be authenticated to access profile", "AUTHENTICATION_REQUIRED");
        }
        return UserProfileDto.fromEntity(user);
    }

    public PhoneCheckResponse checkPhoneExists(@NotBlank String phone) {
        if (isValidPhone(phone)) {
            throw new BadRequestException("Phone number format is invalid; use international format (e.g., +1234567890)", "INVALID_PHONE_FORMAT");
        }
        boolean exists = userRepository.existsByPhoneNumber(phone);
        return new PhoneCheckResponse(exists);
    }

    @Transactional
    public UserProfileDto switchRole(SwitchRoleRequest request) {
        User user = jwtService.getCurrentUser();
        if (user == null) {
            throw new UnauthorizedException("User must be authenticated to switch roles", "AUTHENTICATION_REQUIRED");
        }
        if (request == null || request.getRole() == null) {
            throw new BadRequestException("Target role is required to switch", "MISSING_REQUIRED_FIELDS");
        }
        if (!user.getRoles().contains(request.getRole())) {
            throw new ForbiddenException("User does not have permission to switch to the requested role", "ROLE_NOT_PERMITTED");
        }
        user.setRoles(EnumSet.of(request.getRole()));
        userRepository.save(user);
        if (request.getRole() == RoleType.TEACHER) {
            teacherProfileRepository.findByUser(user).orElseGet(() -> {
                TeacherProfile tp = new TeacherProfile();
                tp.setUser(user);
                return teacherProfileRepository.save(tp);
            });
        }
        return UserProfileDto.fromEntity(user);
    }

    @Transactional
    public AuthResponse impersonate(ImpersonateRequest request) {
        User admin = jwtService.getCurrentUser();
        if (admin == null || !admin.getRoles().contains(RoleType.ADMIN)) {
            throw new ForbiddenException("Only administrators are authorized to impersonate users", "ADMIN_ACCESS_REQUIRED");
        }
        if (request == null || request.getTargetUserId() == null) {
            throw new BadRequestException("Target user ID is required for impersonation", "MISSING_REQUIRED_FIELDS");
        }
        User target = userRepository.findById(request.getTargetUserId())
                .orElseThrow(() -> new NotFoundException("The specified target user was not found", "USER_NOT_FOUND"));
        log.info("Admin {} impersonating user {}", admin.getId(), target.getId());
        return AuthResponse.builder()
                .token(jwtService.issueAccessToken(target))
                .refreshToken(jwtService.issueRefreshToken(target))
                .message("Impersonation successful")
                .build();
    }

    private boolean isValidPhone(String phone) {
        if (phone == null) return true;
        return !phone.matches("^\\+998\\d{9}$");
    }


    private boolean isValidEmail(String email) {
        if (email == null) return true;
        return !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }


    private boolean isValidUrl(String url) {
        return url != null && url.matches("^(https?|ftp)://[\\w-]+(\\.[\\w-]+)+(/[\\w-./?%&=]*)?$");
    }

    private boolean isValidProvider(String provider) {
        return provider != null && Set.of("google", "facebook", "apple").contains(provider.toLowerCase());
    }
}