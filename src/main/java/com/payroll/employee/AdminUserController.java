package com.payroll.employee;

import com.payroll.employee.model.Employee;
import com.payroll.employee.repository.EmployeeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;

import java.util.Map;

@RestController
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public AdminUserController(
            UserRepository userRepository,
            EmployeeRepository employeeRepository,
            PasswordEncoder passwordEncoder,
            AuditService auditService) {

        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    @PostMapping
    public ResponseEntity<?> createEmployeeAccount(
            @RequestBody CreateEmployeeAccountRequest request) {

        if (request.getEmployeeId() <= 0
                || request.getUsername() == null
                || request.getUsername().isBlank()
                || request.getPassword() == null
                || request.getPassword().length() < 8) {

            return ResponseEntity.badRequest().body(
                    Map.of("error",
                            "Provide a valid employee ID, username, and password of at least 8 characters.")
            );
        }

        String username = request.getUsername().trim();

        if (userRepository.findByUsername(username).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    Map.of("error", "Username already exists")
            );
        }

        Employee employee = employeeRepository
                .findByIdAndActiveTrue(request.getEmployeeId())
                .orElse(null);

        if (employee == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("error", "Employee not found")
            );
        }

        if (userRepository.existsByEmployee_Id(employee.getId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    Map.of("error",
                            "This employee already has a login account")
            );
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(
                passwordEncoder.encode(request.getPassword()));
        user.setRole("EMPLOYEE");
        user.setEmployee(employee);

        User savedUser = userRepository.save(user);

        auditService.record(AuditAction.LOGIN_CREATED, "EMPLOYEE", employee.getId(),
                "Username: " + savedUser.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                        "message", "Employee account created successfully",
                        "username", savedUser.getUsername(),
                        "employeeId", employee.getId(),
                        "role", savedUser.getRole()
                )
        );
    }

    @PostMapping("/{employeeId}/password")
    public ResponseEntity<?> resetPassword(
            @PathVariable int employeeId,
            @RequestBody ResetPasswordRequest request) {

        if (request == null
                || request.newPassword() == null
                || request.newPassword().isBlank()
                || request.newPassword().length() < 8) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Password must be at least 8 characters."));
        }

        User user = userRepository.findByEmployee_Id(employeeId).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("error", "This employee has no login account"));
        }

        user.setPassword(passwordEncoder.encode(request.newPassword()));
        user.setPasswordChangedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS));
        userRepository.save(user);
        auditService.record(AuditAction.PASSWORD_RESET, "EMPLOYEE", employeeId,
                "Login: " + user.getUsername());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/employee/{employeeId}")
    public Map<String, Object> loginInfo(@PathVariable int employeeId) {
        User user = userRepository.findByEmployee_Id(employeeId).orElse(null);
        if (user == null) {
            return Map.of("hasLogin", false);
        }
        Map<String, Object> info = new HashMap<>();
        info.put("hasLogin", true);
        info.put("username", user.getUsername());
        info.put("lastLoginAt", user.getLastLoginAt());
        info.put("lastSeenAt", user.getLastSeenAt());
        return info;
    }
}