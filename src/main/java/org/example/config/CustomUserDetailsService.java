package org.example.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.entity.User;
import org.example.repository.UserRepository;
import org.example.security.UserPrincipal;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    @Cacheable(value = "users", key = "#usernameOrPhone")
    public UserDetails loadUserByUsername(String usernameOrPhone) {
        if (usernameOrPhone == null || usernameOrPhone.trim().isEmpty()) {
            throw new UsernameNotFoundException("Username or phone cannot be empty");
        }
        User user = userRepository.findByPhoneNumber(usernameOrPhone)
                .or(() -> userRepository.findByEmail(usernameOrPhone))
                .or(() -> {
                    try {
                        Long id = Long.parseLong(usernameOrPhone);
                        return userRepository.findById(id);
                    } catch (NumberFormatException ex) {
                        return java.util.Optional.empty();
                    }
                })
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + usernameOrPhone));
        if (!user.isPhoneVerified()) {
            throw new UsernameNotFoundException("User phone not verified: " + usernameOrPhone);
        }
        return UserPrincipal.fromUser(user);
    }

    @Cacheable(value = "users", key = "#userId")
    public UserDetails loadUserById(Long userId) {
        if (userId == null) {
            throw new UsernameNotFoundException("User ID cannot be null");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with ID: " + userId));
        return UserPrincipal.fromUser(user);
    }

    public boolean userExistsByPhone(String phoneNumber) {
        return phoneNumber != null && userRepository.existsByPhoneNumber(phoneNumber);
    }

    public boolean userExistsByEmail(String email) {
        return email != null && userRepository.existsByEmail(email);
    }
}