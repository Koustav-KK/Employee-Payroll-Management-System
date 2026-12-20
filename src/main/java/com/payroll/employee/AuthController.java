package com.payroll.employee;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.Instant;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public AuthController(JwtService jwtService,
                          UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          AuditService auditService) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        User user = userRepository
                .findByUsername(request.getUsername())
                .orElse(null);

        if (user == null ||
                !passwordEncoder.matches(
                        request.getPassword(), user.getPassword())) {
            auditService.recordAs(request.getUsername(), AuditAction.LOGIN_FAILED,
                    user == null ? "Unknown username" : "Wrong password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Wrong username or password"));
        }

        if (user.getEmployee() != null && !user.getEmployee().isActive()) {
            auditService.recordAs(user.getUsername(), AuditAction.LOGIN_FAILED,
                    "Account deactivated");
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ErrorResponse("This account has been deactivated"));
        }

        Instant now = Instant.now();
        user.setLastLoginAt(now);
        user.setLastSeenAt(now);
        userRepository.save(user);

        auditService.recordAs(user.getUsername(), AuditAction.LOGIN_SUCCESS, null);

        String token = jwtService.generateToken(
                user.getUsername(),
                user.getRole()
        );
        return ResponseEntity.ok(token);
    }
}