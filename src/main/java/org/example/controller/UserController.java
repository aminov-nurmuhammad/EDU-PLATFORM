package org.example.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.request.UpdateUserProfileRequest;
import org.example.response.CoursePurchaseDto;
import org.example.response.PageDto;
import org.example.response.UserProfileDto;
import org.example.response.UserSummaryDto;
import org.example.service.UserService;
import org.springframework.http.ResponseEntity;
 
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserProfileDto> me() {
        return ResponseEntity.ok(userService.getCurrentUserProfile());
    }

    @PutMapping("/me")
    public ResponseEntity<UserProfileDto> updateMe(@Valid @RequestBody UpdateUserProfileRequest request) {
        return ResponseEntity.ok(userService.updateProfile(request));
    }

    @PostMapping("/me/photo")
    public ResponseEntity<Void> uploadPhoto(@RequestParam String file) {
        userService.uploadPhoto(file);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/purchases")
    public ResponseEntity<PageDto<CoursePurchaseDto>> userPurchases(@PathVariable Long id,
                                                                    @RequestParam(defaultValue = "0") int page,
                                                                    @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(userService.getUserPurchases(id, page, size));
    }

    @GetMapping("/search")
    public ResponseEntity<PageDto<UserSummaryDto>> search(@RequestParam String q,
                                                          @RequestParam(defaultValue = "0") int page,
                                                          @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(userService.search(q, page, size));
    }
}