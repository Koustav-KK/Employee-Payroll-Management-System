
package com.payroll.employee;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/payroll")
public class PayslipController {
    private final PayslipService payslipService;
    private final PayrollRepository payrollRepository;
    private final UserRepository userRepository;

    public PayslipController(PayslipService payslipService,
                             PayrollRepository payrollRepository,
                             UserRepository userRepository) {
        this.payslipService = payslipService;
        this.payrollRepository = payrollRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/{payrollId}/payslip")
    public ResponseEntity<?> downloadPayslip(
            @PathVariable Long payrollId,
            Authentication authentication) {

        Payroll payroll = payrollRepository.findById(payrollId)
                .orElse(null);

        if (payroll == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Payment record not found"));
        }

        String username = authentication.getName();

        User user = userRepository.findByUsername(username)
                .orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).
                    body(new ErrorResponse("User account not found"));
        }

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin &&
                (user.getEmployee() == null ||
                        user.getEmployee().getId() !=
                                payroll.getEmployee().getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ErrorResponse("You can only download your own payslips"));
        }

        byte[] pdf = payslipService.generatePayslip(payrollId);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=payslip-" + payrollId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
