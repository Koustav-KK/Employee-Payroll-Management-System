package com.payroll.employee;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Component
@ConditionalOnProperty(name = "app.photo-storage", havingValue = "local", matchIfMissing = true)
public class LocalPhotoStorage implements PhotoStorage {

    private final Path directory = Paths.get("uploads", "employee-photos").toAbsolutePath().normalize();

    @Override
    public void save(String filename, InputStream data, long size, String contentType) throws IOException {
        Files.createDirectories(directory);
        Files.copy(data, resolve(filename), StandardCopyOption.REPLACE_EXISTING);
    }

    @Override
    public byte[] load(String filename) throws IOException {
        Path path = resolve(filename);
        return Files.isRegularFile(path) ? Files.readAllBytes(path) : null;
    }

    @Override
    public void delete(String filename) throws IOException {
        Files.deleteIfExists(resolve(filename));
    }

    private Path resolve(String filename) {
        Path path = directory.resolve(filename).normalize();
        if (!path.startsWith(directory)) {
            throw new IllegalArgumentException("Invalid file path");
        }
        return path;
    }
}