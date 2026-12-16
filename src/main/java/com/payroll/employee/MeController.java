package com.payroll.employee;

import com.payroll.employee.model.Employee;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MeController {
    private final UserRepository userRepository;

    public MeController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<Employee> getMe(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new EmployeeNotFoundException("User account not found"));

        Employee employee = user.getEmployee();

        if (employee == null || !employee.isActive()) {
            throw new EmployeeNotFoundException("This login is not linked to an employee");
        }

        return ResponseEntity.ok(employee);
    }
}
