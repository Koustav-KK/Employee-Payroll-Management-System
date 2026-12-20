
package com.payroll.employee;

import com.payroll.employee.model.Employee;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.CacheControl;
import java.time.Duration;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/employees")
public class EmployeePhotoController {

    private final EmployeePhotoService employeePhotoService;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public EmployeePhotoController(
            EmployeePhotoService employeePhotoService,
            UserRepository userRepository,
            AuditService auditService) {
        this.employeePhotoService = employeePhotoService;
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @PostMapping("/{employeeId}/photo")
    public ResponseEntity<?> uploadPhoto(
            @PathVariable int employeeId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Authentication required"));
        }

        String username = authentication.getName();

        User user = userRepository.findByUsername(username).orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "User account not found"));
        }

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {
            Employee employee = user.getEmployee();

            if (employee == null || employee.getId() != employeeId) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error",
                                "You can only upload your own profile photo"));
            }
        }

        try {
            String photoUrl =
                    employeePhotoService.uploadPhoto(employeeId, file);
            auditService.record(AuditAction.PHOTO_CHANGED, "EMPLOYEE", employeeId, "Uploaded");

            return ResponseEntity.ok(Map.of(
                    "message", "Profile photo uploaded successfully",
                    "photoUrl", photoUrl
            ));

        } catch (EmployeeNotFoundException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", exception.getMessage()));

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", exception.getMessage()));

        } catch (IOException exception) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Unable to save the profile photo"));
        }
    }


    @GetMapping("/{employeeId}/photo")
    public ResponseEntity<?> getPhoto(
            @PathVariable int employeeId,
            Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Authentication required"));
        }

        String username = authentication.getName();

        User user = userRepository.findByUsername(username).orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "User account not found"));
        }

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {
            Employee employee = user.getEmployee();

            if (employee == null || employee.getId() != employeeId) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error",
                                "You can only view your own profile photo"));
            }
        }

        try {
            Resource photo = employeePhotoService.getPhoto(employeeId);

            String filename = photo.getFilename();

            MediaType mediaType = filename != null
                    && filename.endsWith(".png")
                    ? MediaType.IMAGE_PNG
                    : MediaType.IMAGE_JPEG;

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .cacheControl(CacheControl.maxAge(Duration.ofDays(7)).cachePrivate())
                    .body(photo);

        } catch (EmployeeNotFoundException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", exception.getMessage()));

        } catch (IOException exception) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Unable to retrieve the profile photo"));
        }
    }

    @DeleteMapping("/{employeeId}/photo")
    public ResponseEntity<?> deletePhoto(
            @PathVariable int employeeId,
            Authentication authentication)
    {
        if (authentication == null || !authentication.isAuthenticated())
        {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Authentication required"));
        }

        User user = userRepository.findByUsername(authentication.getName()).orElse(null);
        if(user == null)
        {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "User account not found"));
        }

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin){
            Employee employee = user.getEmployee();

            if (employee == null || employee.getId() != employeeId)
            {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "You can only remove your own profile photo"));
            }
        }

        try {
            employeePhotoService.deletePhoto(employeeId);
            auditService.record(AuditAction.PHOTO_CHANGED, "EMPLOYEE", employeeId, "Removed");
            return ResponseEntity.noContent().build();

        } catch (EmployeeNotFoundException exception)
        {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", exception.getMessage()));
        }

    }

}
