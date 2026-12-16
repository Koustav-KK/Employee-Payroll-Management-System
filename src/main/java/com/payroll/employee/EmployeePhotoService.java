package com.payroll.employee;

import com.payroll.employee.model.Employee;
import com.payroll.employee.repository.EmployeeRepository;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;

@Service
public class EmployeePhotoService {

    private final EmployeeRepository employeeRepository;
    private final PhotoStorage photoStorage;

    private static final Set<String> ALLOWED_TYPES =
            Set.of("image/jpeg", "image/png", "image/webp");

    public EmployeePhotoService(EmployeeRepository employeeRepository,
                                PhotoStorage photoStorage) {
        this.employeeRepository = employeeRepository;
        this.photoStorage = photoStorage;
    }

    public String uploadPhoto(int employeeId, MultipartFile file)
            throws IOException {

        Employee employee = employeeRepository.findByIdAndActiveTrue(employeeId)
                .orElseThrow(() ->
                        new EmployeeNotFoundException("Employee not found"));

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a photo");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Photo size must not exceed 5 MB");
        }

        String contentType = file.getContentType();

        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new IllegalArgumentException(
                    "Only JPEG, PNG and WebP images are allowed");
        }

        if (contentType.equals("image/webp")) {
            throw new IllegalArgumentException(
                    "WebP uploads are not supported yet. Use JPEG or PNG.");
        }

        try (InputStream inputStream = file.getInputStream()) {
            BufferedImage image = ImageIO.read(inputStream);

            if (image == null) {
                throw new IllegalArgumentException(
                        "The uploaded file is not a valid JPEG or PNG image");
            }
        }

        String extension = contentType.equals("image/jpeg")
                ? ".jpg" : ".png";

        String filename = UUID.randomUUID() + extension;

        try (InputStream inputStream = file.getInputStream()) {
            photoStorage.save(filename, inputStream, file.getSize(), contentType);
        }

        String oldPhotoUrl = employee.getPhotoUrl();

        employee.setPhotoUrl("/employee-photos/" + filename);
        employeeRepository.save(employee);

        deletePhotoFile(oldPhotoUrl);

        return employee.getPhotoUrl();
    }

    public Resource getPhoto(int employeeId) throws IOException {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new EmployeeNotFoundException("Employee not found"));

        String photoUrl = employee.getPhotoUrl();

        if (photoUrl == null || photoUrl.isBlank()) {
            throw new EmployeeNotFoundException(
                    "This employee has no profile photo");
        }

        String filename = filenameOf(photoUrl);
        byte[] bytes = photoStorage.load(filename);

        if (bytes == null) {
            throw new EmployeeNotFoundException("Profile photo not found");
        }

        return new ByteArrayResource(bytes) {
            @Override
            public String getFilename() {
                return filename;
            }
        };
    }

    public void deletePhoto(int employeeId) {

        Employee employee = employeeRepository.findByIdAndActiveTrue(employeeId)
                .orElseThrow(() ->
                        new EmployeeNotFoundException("Employee not found"));

        String oldPhotoUrl = employee.getPhotoUrl();

        if (oldPhotoUrl == null || oldPhotoUrl.isBlank()) {
            return;
        }

        employee.setPhotoUrl(null);
        employeeRepository.save(employee);

        deletePhotoFile(oldPhotoUrl);
    }

    private void deletePhotoFile(String photoUrl) {
        if (photoUrl == null || photoUrl.isBlank()) {
            return;
        }

        try {
            photoStorage.delete(filenameOf(photoUrl));
        } catch (IOException | RuntimeException e) {
            // Old photo couldn't be removed; ignore so the main action still succeeds
        }
    }

    private String filenameOf(String photoUrl) {
        return Path.of(photoUrl).getFileName().toString();
    }
}