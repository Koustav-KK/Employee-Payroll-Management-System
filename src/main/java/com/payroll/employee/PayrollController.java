
package com.payroll.employee;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payroll")
public class PayrollController {

    private final PayrollService payrollService;
    private final UserRepository userRepository;

    public PayrollController(
            PayrollService payrollService,
            UserRepository userRepository) {
        this.payrollService = payrollService;
        this.userRepository = userRepository;
    }

    @PostMapping("/process")
    public ResponseEntity<List<Payroll>> processPayroll(
            @RequestParam int month,
            @RequestParam int year) {

        List<Payroll> processedPayroll =
                payrollService.processMonthlyPayroll(month, year);

        return ResponseEntity.ok(processedPayroll);
    }

    @GetMapping("/employee/{employeeId}/history")
    public ResponseEntity<?> getPayrollHistory(
            @PathVariable int employeeId,
            Authentication authentication) {

        String username = authentication.getName();

        User user = userRepository.findByUsername(username)
                .orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    new ErrorResponse("User account not found")
            );
        }

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin &&
                (user.getEmployee() == null ||
                        user.getEmployee().getId() != employeeId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse("You can only view your own payroll history"));
        }

        List<Payroll> history =
                payrollService.getPayrollHistory(employeeId);

        return ResponseEntity.ok(history);
    }
}
