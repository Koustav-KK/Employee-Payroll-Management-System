package com.payroll.employee;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.azure.storage.blob.models.BlobHttpHeaders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.InputStream;

@Component
@ConditionalOnProperty(name = "app.photo-storage", havingValue = "azure")
public class AzureBlobPhotoStorage implements PhotoStorage {

    private final BlobContainerClient container;

    public AzureBlobPhotoStorage(
            @Value("${azure.storage.connection-string}") String connectionString,
            @Value("${azure.storage.container}") String containerName) {

        this.container = new BlobServiceClientBuilder()
                .connectionString(connectionString)
                .buildClient()
                .getBlobContainerClient(containerName);
        this.container.createIfNotExists();
    }

    @Override
    public void save(String filename, InputStream data, long size, String contentType) {
        BlobClient blob = container.getBlobClient(filename);
        blob.upload(data, size, true);
        blob.setHttpHeaders(new BlobHttpHeaders().setContentType(contentType));
    }

    @Override
    public byte[] load(String filename) {
        BlobClient blob = container.getBlobClient(filename);
        return blob.exists() ? blob.downloadContent().toBytes() : null;
    }

    @Override
    public void delete(String filename) {
        container.getBlobClient(filename).deleteIfExists();
    }
}