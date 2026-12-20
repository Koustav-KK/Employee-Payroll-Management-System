package com.payroll.employee;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@RestController
@RequestMapping("/me")
public class AccountController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public AccountController(UserRepository userRepository,
                             PasswordEncoder passwordEncoder,
                             AuditService auditService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }
    @PostMapping("/password")
    public ResponseEntity<?> changePassword(
            @RequestBody ChangePasswordRequest request,
            Authentication authentication) {

        if (request == null
                || request.currentPassword() == null
                || request.newPassword() == null
                || request.newPassword().isBlank()
                || request.newPassword().length() < 8) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "New password must be at least 8 characters."));
        }
        User user = userRepository.findByUsername(authentication.getName()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Authentication required"));
        }

        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Current password is wrong"));
        }

        if (passwordEncoder.matches(request.newPassword(), user.getPassword())) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "New password must be different from the current one"));
        }

        user.setPassword(passwordEncoder.encode(request.newPassword()));
        user.setPasswordChangedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS));
        userRepository.save(user);
        auditService.record(AuditAction.PASSWORD_CHANGED, "USER", user.getUsername(), null);
        return ResponseEntity.noContent().build();
    }
}