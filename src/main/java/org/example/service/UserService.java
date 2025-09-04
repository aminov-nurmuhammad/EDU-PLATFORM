package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.CoursePurchase;
import org.example.entity.User;
import org.example.repository.CoursePurchaseRepository;
import org.example.repository.UserRepository;
import org.example.request.UpdateUserProfileRequest;
import org.example.response.CoursePurchaseDto;
import org.example.response.PageDto;
import org.example.response.UserProfileDto;
import org.example.response.UserSummaryDto;
import org.example.util.JwtService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final CoursePurchaseRepository purchaseRepository;
    private final JwtService jwtService;

    public UserProfileDto getCurrentUserProfile() {
        return UserProfileDto.fromEntity(jwtService.getCurrentUser());
    }

    @Transactional
    public UserProfileDto updateProfile(UpdateUserProfileRequest request) {
        User u = jwtService.getCurrentUser();
        if (request.getFirstName() != null) u.setFirstName(request.getFirstName());
        if (request.getLastName() != null) u.setLastName(request.getLastName());
        if (request.getDateOfBirth() != null) u.setDateOfBirth(request.getDateOfBirth());
        if (request.getJobTitle() != null) u.setJob(request.getJobTitle());
        if (request.getCountry() != null) u.setCountry(request.getCountry());
        if (request.getCity() != null) u.setCity(request.getCity());
        if (request.getGender() != null) u.setGender(request.getGender());
        if (request.getProfileImageUrl() != null) u.setProfileImageUrl(request.getProfileImageUrl());
        if (request.getEmail() != null) u.setEmail(request.getEmail());
        u.setUpdatedAt(Instant.now());
        userRepository.save(u);
        return UserProfileDto.fromEntity(u);
    }

    public void uploadPhoto(String file) {
        User u = jwtService.getCurrentUser();
        u.setProfileImageUrl(file);
        u.setUpdatedAt(Instant.now());
        userRepository.save(u);
    }

    public PageDto<CoursePurchaseDto> getUserPurchases(Long id, int page, int size) {
        Pageable p = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "purchasedAt"));
        Page<CoursePurchase> pg = purchaseRepository.findByBuyerId(id, p);
        List<CoursePurchaseDto> items = pg.getContent().stream().map(CoursePurchaseDto::fromEntity).collect(Collectors.toList());
        return new PageDto<>(items, pg.getTotalElements(), pg.getNumber(), pg.getSize());
    }

    public PageDto<UserSummaryDto> search(String q, int page, int size) {
        Pageable p = PageRequest.of(page, size);
        Page<User> pg = userRepository.searchByNameOrEmail(q, p);
        List<UserSummaryDto> items = pg.getContent().stream().map(UserSummaryDto::fromEntity).collect(Collectors.toList());
        return new PageDto<>(items, pg.getTotalElements(), pg.getNumber(), pg.getSize());
    }
}